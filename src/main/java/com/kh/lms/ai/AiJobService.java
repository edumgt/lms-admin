package com.kh.lms.ai;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.kh.lms.role.TeacherScope;
import com.kh.lms.rule.RuleAssetService;

/**
 * AI 파이프라인 작업 큐 (lms_ai_job / lms_ai_job_log).
 *
 * enqueue → (worker) processDue → client.submit → SUCCEEDED | ACCEPTED(콜백 대기) | FAILED(재시도) | DEAD
 * 요청 페이로드는 항상 {@link Deidentifier} 를 거쳐 저장·전송된다.
 */
@Service
public class AiJobService {

    private static final Logger log = LoggerFactory.getLogger(AiJobService.class);
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AiPipelineClient client;
    private final RuleAssetService rules;
    private final Map<AiJobType, AiJobResultHandler> handlers = new EnumMap<>(AiJobType.class);
    private final int runningTimeoutMinutes;

    public AiJobService(JdbcTemplate jdbc, ObjectMapper json, AiPipelineClient client, RuleAssetService rules,
            List<AiJobResultHandler> handlerBeans, AiPipelineProperties props) {
        this.jdbc = jdbc;
        this.json = json;
        this.client = client;
        this.rules = rules;
        this.runningTimeoutMinutes = props.getRunningTimeoutMinutes();
        for (AiJobResultHandler h : handlerBeans) {
            handlers.put(h.type(), h);
        }
    }

    public String clientName() {
        return client.name();
    }

    // ------------------------------------------------------------------ enqueue

    /**
     * 작업 등록. input 은 도메인 데이터(점수·오답 등)이며 여기서 비식별 처리된다.
     * @return lms_ai_job.sn
     */
    public long enqueue(AiJobType type, Long studentSn, String refTable, Long refSn, Map<String, Object> input, String requestedBy) {
        Deidentifier.Result cleaned = Deidentifier.clean(input == null ? Map.of() : input);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("jobType", type.name());
        payload.put("studentId", studentSn);
        Optional<Map<String, Object>> prompt = rules.active(type.promptCode);
        prompt.ifPresent(p -> payload.put("prompt", Map.of("code", p.get("code"), "version", p.get("version"), "content", p.get("content"))));
        payload.put("input", cleaned.payload());

        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement("INSERT INTO lms_ai_job (job_type, student_sn, ref_table, ref_sn, prompt_sn, request_payload, requested_by) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)", new String[] { "sn" });
            ps.setString(1, type.name());
            ps.setObject(2, studentSn);
            ps.setString(3, refTable != null ? refTable : type.defaultRefTable);
            ps.setObject(4, refSn);
            ps.setObject(5, prompt.map(p -> ((Number) p.get("sn")).longValue()).orElse(null));
            ps.setString(6, toJson(payload));
            ps.setString(7, requestedBy);
            return ps;
        }, key);
        long sn = key.getKey().longValue();
        logEvent(sn, "QUEUED", "removedKeys=" + cleaned.removedKeys() + ", maskedValues=" + cleaned.maskedValues()
                + (prompt.isEmpty() ? ", prompt=none" : ", prompt=" + prompt.get().get("code") + " v" + prompt.get().get("version")));
        return sn;
    }

    // ------------------------------------------------------------------ worker

    /** 기한이 된 QUEUED 작업을 최대 limit 개 처리하고, 오래 RUNNING 인 작업은 실패 처리한다. @return 처리한 개수 */
    public int processDue(int limit) {
        expireStuckRunning();
        List<Map<String, Object>> due = jdbc.queryForList(
                "SELECT sn FROM lms_ai_job WHERE status = 'QUEUED' AND next_attempt_at <= NOW() ORDER BY next_attempt_at, sn LIMIT " + Math.max(1, limit));
        int n = 0;
        for (Map<String, Object> row : due) {
            long sn = ((Number) row.get("sn")).longValue();
            // 낙관적 선점: 다른 인스턴스가 먼저 가져갔으면 0행
            int claimed = jdbc.update("UPDATE lms_ai_job SET status = 'RUNNING', attempts = attempts + 1, started_at = NOW(), last_error = NULL "
                    + "WHERE sn = ? AND status = 'QUEUED'", sn);
            if (claimed == 0) {
                continue;
            }
            runOne(sn);
            n++;
        }
        return n;
    }

    private void runOne(long sn) {
        Map<String, Object> job = find(sn).orElseThrow();
        AiJobType type = AiJobType.parse((String) job.get("job_type"));
        logEvent(sn, "STARTED", "adapter=" + client.name() + ", attempt=" + job.get("attempts"));
        try {
            Map<String, Object> payload = fromJson((String) job.get("request_payload"));
            AiPipelineResponse res = client.submit(sn, type, payload);
            if (res.isAccepted()) {
                jdbc.update("UPDATE lms_ai_job SET external_id = ? WHERE sn = ?", res.externalId(), sn);
                logEvent(sn, "ACCEPTED", "awaiting callback, externalId=" + res.externalId());
                return; // RUNNING 유지, /api/ai/callbacks/{sn} 로 완료
            }
            if (res.isSucceeded()) {
                complete(sn, res.result(), res.externalId());
            } else {
                fail(sn, res.error() == null ? "pipeline returned FAILED" : res.error());
            }
        } catch (RuntimeException e) {
            fail(sn, e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }

    /** 외부 파이프라인 비동기 콜백 처리 */
    public void callback(long sn, String status, Map<String, Object> result, String error) {
        Map<String, Object> job = find(sn).orElseThrow(() -> new IllegalArgumentException("job not found: " + sn));
        if (!"RUNNING".equals(job.get("status"))) {
            throw new IllegalStateException("job " + sn + " is " + job.get("status") + ", not awaiting callback");
        }
        logEvent(sn, "CALLBACK", "status=" + status);
        if ("SUCCEEDED".equalsIgnoreCase(status)) {
            complete(sn, result == null ? Map.of() : result, (String) job.get("external_id"));
        } else {
            fail(sn, error == null ? "callback reported failure" : error);
        }
    }

    private void complete(long sn, Map<String, Object> result, String externalId) {
        Map<String, Object> job = find(sn).orElseThrow();
        AiJobType type = AiJobType.parse((String) job.get("job_type"));
        AiJobResultHandler handler = handlers.get(type);
        try {
            if (handler != null) {
                handler.onSuccess(job, result);
            }
        } catch (RuntimeException e) {
            fail(sn, "result handler failed: " + e.getMessage());
            return;
        }
        jdbc.update("UPDATE lms_ai_job SET status = 'SUCCEEDED', response_payload = ?, external_id = COALESCE(?, external_id), finished_at = NOW() WHERE sn = ?",
                toJson(result), externalId, sn);
        logEvent(sn, "SUCCEEDED", handler == null ? "stored (no result handler for " + type + ")" : "applied by " + handler.getClass().getSimpleName());
    }

    private void fail(long sn, String error) {
        Map<String, Object> job = find(sn).orElseThrow();
        int attempts = ((Number) job.get("attempts")).intValue();
        int max = ((Number) job.get("max_attempts")).intValue();
        String err = error.length() > 1900 ? error.substring(0, 1900) : error;
        if (attempts >= max) {
            jdbc.update("UPDATE lms_ai_job SET status = 'DEAD', last_error = ?, finished_at = NOW() WHERE sn = ?", err, sn);
            logEvent(sn, "DEAD", "attempts exhausted (" + attempts + "/" + max + "): " + err);
            log.error("AI job {} dead after {} attempts: {}", sn, attempts, err);
        } else {
            long backoffMinutes = (long) Math.pow(2, attempts); // 2, 4, 8 분
            Timestamp next = Timestamp.from(Instant.now().plus(backoffMinutes, ChronoUnit.MINUTES));
            jdbc.update("UPDATE lms_ai_job SET status = 'QUEUED', last_error = ?, next_attempt_at = ? WHERE sn = ?", err, next, sn);
            logEvent(sn, "RETRY", "attempt " + attempts + " failed, next in " + backoffMinutes + "m: " + err);
            log.warn("AI job {} failed (attempt {}/{}), retry in {}m: {}", sn, attempts, max, backoffMinutes, err);
        }
    }

    private void expireStuckRunning() {
        List<Map<String, Object>> stuck = jdbc.queryForList(
                "SELECT sn FROM lms_ai_job WHERE status = 'RUNNING' AND started_at < NOW() - INTERVAL ? MINUTE", runningTimeoutMinutes);
        for (Map<String, Object> row : stuck) {
            fail(((Number) row.get("sn")).longValue(), "no result within " + runningTimeoutMinutes + " minutes");
        }
    }

    /** 사람이 재처리 요청: DEAD/FAILED → QUEUED, 시도 횟수 초기화 */
    public void retry(long sn, String actor) {
        int n = jdbc.update("UPDATE lms_ai_job SET status = 'QUEUED', attempts = 0, next_attempt_at = NOW(), finished_at = NULL WHERE sn = ? AND status IN ('DEAD', 'FAILED', 'RUNNING')", sn);
        if (n == 0) {
            throw new IllegalStateException("job " + sn + " is not in a retryable state");
        }
        logEvent(sn, "RETRY", "manual retry by " + actor);
    }

    // ------------------------------------------------------------------ queries

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM lms_ai_job WHERE sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public List<Map<String, Object>> logs(long sn) {
        return jdbc.queryForList("SELECT event, detail, created_at FROM lms_ai_job_log WHERE job_sn = ? ORDER BY sn", sn);
    }

    /** @param teacher 강사 userid 면 담당 반 학생의 작업만, null 이면 전체 */
    public List<Map<String, Object>> list(String status, String jobType, Long studentSn, int limit, String teacher) {
        StringBuilder sql = new StringBuilder("SELECT sn, job_type, student_sn, ref_table, ref_sn, status, attempts, max_attempts, next_attempt_at, external_id, last_error, requested_by, created_at, started_at, finished_at FROM lms_ai_job WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status.toUpperCase());
        }
        if (jobType != null && !jobType.isBlank()) {
            sql.append(" AND job_type = ?");
            args.add(jobType.toUpperCase());
        }
        if (studentSn != null) {
            sql.append(" AND student_sn = ?");
            args.add(studentSn);
        }
        if (teacher != null) {
            sql.append(" AND ").append(String.format(TeacherScope.STUDENT_SN_IN, "student_sn"));
            args.add(teacher);
        }
        sql.append(" ORDER BY sn DESC LIMIT ").append(Math.min(Math.max(limit, 1), 200));
        return jdbc.queryForList(sql.toString(), args.toArray());
    }

    /** @param teacher 강사 userid 면 담당 반 학생의 작업만 집계, null 이면 전체 */
    public Map<String, Object> stats(String teacher) {
        Map<String, Object> m = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS n FROM lms_ai_job" + (teacher == null ? "" : " WHERE " + String.format(TeacherScope.STUDENT_SN_IN, "student_sn")) + " GROUP BY status";
        for (Map<String, Object> r : teacher == null ? jdbc.queryForList(sql) : jdbc.queryForList(sql, teacher)) {
            m.put((String) r.get("status"), ((Number) r.get("n")).longValue());
        }
        m.put("adapter", client.name());
        return m;
    }

    // ------------------------------------------------------------------ helpers

    private void logEvent(long sn, String event, String detail) {
        jdbc.update("INSERT INTO lms_ai_job_log (job_sn, event, detail) VALUES (?, ?, ?)", sn, event,
                detail != null && detail.length() > 1900 ? detail.substring(0, 1900) : detail);
    }

    public String toJson(Object o) {
        try {
            return json.writeValueAsString(o);
        } catch (JacksonException e) {
            throw new IllegalStateException(e);
        }
    }

    public Map<String, Object> fromJson(String s) {
        try {
            return s == null || s.isBlank() ? new LinkedHashMap<>() : json.readValue(s, MAP);
        } catch (JacksonException e) {
            throw new IllegalStateException("invalid JSON payload", e);
        }
    }
}
