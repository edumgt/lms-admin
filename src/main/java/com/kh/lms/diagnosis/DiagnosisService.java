package com.kh.lms.diagnosis;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.kh.lms.LmsRows;
import com.kh.lms.ai.AiJobService;
import com.kh.lms.ai.AiJobType;
import com.kh.lms.rule.RuleAssetService;

/**
 * 진단서(lms_diagnosis). 수치(영역 점수·레벨·권장 반)는 채점 코드와 배정 규칙이 정하고, 설명 문구만 AI 큐(DIAGNOSIS)에 요청한다.
 * 대표(OWNER)가 확정하면 lms_student.level_code/class_sn 과 lms_class_student 가 갱신된다.
 */
@Service
public class DiagnosisService {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisService.class);
    public static final String PLACEMENT_RULE = "CLASS_PLACEMENT";
    private static final String COLUMNS = "d.sn, d.student_sn AS studentSn, d.attempt_sn AS attemptSn, d.ai_job_sn AS aiJobSn, d.weak_areas AS weakAreasJson, d.summary_text AS summaryText, "
            + "d.recommend_level AS recommendLevel, d.recommend_class_sn AS recommendClassSn, d.confirmed_class_sn AS confirmedClassSn, d.confirmed_by AS confirmedBy, d.confirmed_at AS confirmedAt, "
            + "d.status, d.created_at AS createdAt, d.updated_at AS updatedAt, s.name AS studentName, m.id AS onlineId, s.grade AS studentGrade, s.school AS studentSchool, s.status AS studentStatus, s.level_code AS studentLevel, "
            + "a.total_score AS totalScore, a.max_score AS maxScore, a.area_scores AS areaScoresJson, a.scored_at AS scoredAt, a.scored_by AS scoredBy, "
            + "rc.name AS recommendClassName, cc.name AS confirmedClassName, j.status AS aiJobStatus, j.last_error AS aiJobError";
    private static final String FROM = " FROM lms_diagnosis d JOIN lms_student s ON s.sn = d.student_sn LEFT JOIN lms_test_attempt a ON a.sn = d.attempt_sn "
            + "LEFT JOIN wiz_member m ON m.id = s.userid LEFT JOIN lms_class rc ON rc.sn = d.recommend_class_sn LEFT JOIN lms_class cc ON cc.sn = d.confirmed_class_sn LEFT JOIN lms_ai_job j ON j.sn = d.ai_job_sn";

    private final JdbcTemplate jdbc;
    private final AiJobService aiJobs;
    private final RuleAssetService rules;
    private final ObjectMapper json;

    public DiagnosisService(JdbcTemplate jdbc, AiJobService aiJobs, RuleAssetService rules, ObjectMapper json) {
        this.jdbc = jdbc;
        this.aiJobs = aiJobs;
        this.rules = rules;
        this.json = json;
    }

    // ------------------------------------------------------------------ 생성 (채점 직후)

    @Transactional
    public long createFromAttempt(long attemptSn, long studentSn, Map<String, Object> areaScores, String level, BigDecimal total, BigDecimal max,
            Map<String, Object> rule, String actor) {
        List<Map<String, Object>> weak = weakAreas(areaScores);
        Long classSn = recommendClass(level);
        jdbc.update("INSERT INTO lms_diagnosis (student_sn, attempt_sn, weak_areas, recommend_level, recommend_class_sn, status) VALUES (?, ?, ?, ?, ?, 'DRAFT')",
                studentSn, attemptSn, toJson(weak), level, classSn);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        enqueueSummary(sn, studentSn, areaScores, weak, level, total, max, actor);
        log.info("diagnosis {} created for student {} (attempt {}, level {}, class {})", sn, studentSn, attemptSn, level, classSn);
        return sn;
    }

    /** 재채점: 수치만 갱신하고 문구는 다시 요청한다 (확정된 진단서는 건드리지 않는다). */
    @Transactional
    public void refreshScores(long sn, Map<String, Object> areaScores, String level, BigDecimal total, BigDecimal max, Map<String, Object> rule, String actor) {
        Map<String, Object> d = find(sn).orElseThrow();
        if ("CONFIRMED".equals(d.get("status"))) {
            return;
        }
        List<Map<String, Object>> weak = weakAreas(areaScores);
        jdbc.update("UPDATE lms_diagnosis SET weak_areas = ?, recommend_level = ?, recommend_class_sn = ? WHERE sn = ?", toJson(weak), level, recommendClass(level), sn);
        enqueueSummary(sn, ((Number) d.get("studentSn")).longValue(), areaScores, weak, level, total, max, actor);
    }

    /** AI 에 설명 문구 요청. 입력은 학생 ID 와 수치뿐 (이름·연락처 없음). */
    @Transactional
    public long enqueueSummary(long sn, long studentSn, Map<String, Object> areaScores, List<Map<String, Object>> weak, String level, BigDecimal total, BigDecimal max, String actor) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("studentId", studentSn);
        input.put("level", level);
        input.put("totalScore", total);
        input.put("maxScore", max);
        input.put("areaScores", areaScores);
        input.put("weakAreas", weak.stream().filter(w -> !"A".equals(w.get("level"))).map(w -> w.get("area")).toList());
        long jobSn = aiJobs.enqueue(AiJobType.DIAGNOSIS, studentSn, "lms_diagnosis", sn, input, actor);
        jdbc.update("UPDATE lms_diagnosis SET ai_job_sn = ? WHERE sn = ?", jobSn, sn);
        return jobSn;
    }

    @Transactional
    public Map<String, Object> regenerate(long sn, String actor) {
        Map<String, Object> d = detail(sn);
        if (d.get("areaScores") == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "채점 결과가 없는 진단서는 문구를 생성할 수 없습니다.");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> areaScores = (Map<String, Object>) d.get("areaScores");
        enqueueSummary(sn, ((Number) d.get("studentSn")).longValue(), areaScores, weakAreas(areaScores), String.valueOf(d.get("recommendLevel")),
                toDecimal(d.get("totalScore")), toDecimal(d.get("maxScore")), actor);
        return detail(sn);
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> weakAreas(Map<String, Object> areaScores) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, Object> e : areaScores.entrySet()) {
            Map<String, Object> v = (Map<String, Object>) e.getValue();
            if (v.get("max") == null || toDecimal(v.get("max")).signum() == 0) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("area", e.getKey());
            m.put("label", LmsRows.areaLabel(e.getKey()));
            m.put("score", v.get("score"));
            m.put("max", v.get("max"));
            m.put("pct", v.get("pct"));
            m.put("level", v.get("level"));
            out.add(m);
        }
        out.sort((x, y) -> toDecimal(x.get("pct")).compareTo(toDecimal(y.get("pct"))));
        return out;
    }

    /**
     * 배정 규칙 CLASS_PLACEMENT {"byLevel":{"A":[classSn...]}}: 레벨의 후보 반 중 정원이 남은 첫 반.
     * 후보가 없으면 같은 level_code 의 ACTIVE 반 중 인원이 가장 적은 반. 없으면 null (대표가 직접 고른다).
     */
    @SuppressWarnings("unchecked")
    public Long recommendClass(String level) {
        Optional<Map<String, Object>> rule = rules.active(PLACEMENT_RULE);
        if (rule.isPresent()) {
            Map<String, Object> m = fromJson(String.valueOf(rule.get().get("content")));
            if (m != null && m.get("byLevel") instanceof Map<?, ?> byLevel && byLevel.get(level) instanceof List<?> cands) {
                for (Object c : cands) {
                    long classSn = (long) toDecimal(c).doubleValue();
                    List<Map<String, Object>> rows = jdbc.queryForList("SELECT c.sn, c.capacity, (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL) AS members "
                            + "FROM lms_class c WHERE c.sn = ? AND c.status = 'ACTIVE'", classSn);
                    if (!rows.isEmpty()) {
                        Object cap = rows.get(0).get("capacity");
                        if (cap == null || ((Number) rows.get(0).get("members")).intValue() < ((Number) cap).intValue()) {
                            return classSn;
                        }
                    }
                }
            }
        }
        List<Long> fallback = jdbc.queryForList("SELECT c.sn FROM lms_class c WHERE c.status = 'ACTIVE' AND c.level_code = ? "
                + "AND (c.capacity IS NULL OR c.capacity > (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL)) "
                + "ORDER BY (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL), c.sn LIMIT 1", Long.class, level);
        return fallback.isEmpty() ? null : fallback.get(0);
    }

    // ------------------------------------------------------------------ 조회

    public Map<String, Object> list(String status, String q, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            where.append(" AND d.status = ?");
            args.add(status.toUpperCase());
        }
        if (q != null && !q.isBlank()) {
            where.append(" AND s.name LIKE ?");
            args.add("%" + q.strip() + "%");
        }
        int safeSize = Math.max(5, Math.min(size, 100));
        int safePage = Math.max(1, page);
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + FROM + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + COLUMNS + FROM + where + " ORDER BY d.created_at DESC, d.sn DESC LIMIT ? OFFSET ?", args.toArray());
        items.forEach(this::decorate);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    public Map<String, Object> stats() {
        Map<String, Object> by = new LinkedHashMap<>();
        by.put("DRAFT", 0);
        by.put("CONFIRMED", 0);
        for (Map<String, Object> r : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_diagnosis GROUP BY status")) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("byStatus", by);
        out.put("awaitingSummary", jdbc.queryForObject("SELECT COUNT(*) FROM lms_diagnosis WHERE status = 'DRAFT' AND (summary_text IS NULL OR summary_text = '')", Integer.class));
        out.put("noClass", jdbc.queryForObject("SELECT COUNT(*) FROM lms_diagnosis WHERE status = 'DRAFT' AND recommend_class_sn IS NULL", Integer.class));
        return out;
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLUMNS + FROM + " WHERE d.sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(decorate(rows.get(0)));
    }

    public Map<String, Object> detail(long sn) {
        return find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "진단서가 없습니다."));
    }

    private Map<String, Object> decorate(Map<String, Object> row) {
        LmsRows.normalize(row);
        Object w = row.remove("weakAreasJson");
        row.put("weakAreas", w == null ? List.of() : fromJsonList(String.valueOf(w)));
        Object a = row.remove("areaScoresJson");
        row.put("areaScores", a == null ? null : fromJson(String.valueOf(a)));
        return row;
    }

    // ------------------------------------------------------------------ 수정·확정

    @Transactional
    public Map<String, Object> updateSummary(long sn, String text, String actor) {
        Map<String, Object> d = detail(sn);
        if ("CONFIRMED".equals(d.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "확정된 진단서는 수정할 수 없습니다.");
        }
        if (text == null || text.isBlank() || text.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "설명 문구는 1~4000자여야 합니다.");
        }
        // ai_job_sn 을 비워 두면 뒤늦게 끝난 AI 작업이 운영자가 다듬은 문구를 덮어쓰지 않는다 (DiagnosisResultHandler 가 ai_job_sn 일치를 확인).
        jdbc.update("UPDATE lms_diagnosis SET summary_text = ?, ai_job_sn = NULL WHERE sn = ?", text.strip(), sn);
        log.info("diagnosis {} summary edited by {}", sn, actor);
        return detail(sn);
    }

    /** 대표 확정: 레벨과 반을 학생에게 반영한다. classSn 이 null 이면 레벨만 확정(반은 추후). */
    @Transactional
    public Map<String, Object> confirm(long sn, String level, Long classSn, String actor) {
        Map<String, Object> d = detail(sn);
        if ("CONFIRMED".equals(d.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 확정된 진단서입니다.");
        }
        String lv = level == null || level.isBlank() ? String.valueOf(d.get("recommendLevel")) : level.strip().toUpperCase();
        if (lv.length() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "레벨 코드가 너무 깁니다.");
        }
        long studentSn = ((Number) d.get("studentSn")).longValue();
        if (classSn != null) {
            List<Map<String, Object>> cls = jdbc.queryForList("SELECT sn, status, capacity, (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL) AS members FROM lms_class c WHERE sn = ?", classSn);
            if (cls.isEmpty() || !"ACTIVE".equals(cls.get(0).get("status"))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "활성 반이 아닙니다: " + classSn);
            }
            Object cap = cls.get(0).get("capacity");
            if (cap != null && ((Number) cls.get(0).get("members")).intValue() >= ((Number) cap).intValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "정원이 찬 반입니다: " + classSn);
            }
            jdbc.update("UPDATE lms_class_student SET left_at = CURDATE() WHERE student_sn = ? AND left_at IS NULL AND class_sn <> ?", studentSn, classSn);
            Integer already = jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_student WHERE student_sn = ? AND class_sn = ? AND left_at IS NULL", Integer.class, studentSn, classSn);
            if (already == 0) {
                jdbc.update("INSERT INTO lms_class_student (class_sn, student_sn, joined_at) VALUES (?, ?, ?)", classSn, studentSn, LocalDate.now());
            }
            jdbc.update("UPDATE lms_student SET level_code = ?, class_sn = ?, status = CASE WHEN status IN ('PROSPECT','TESTED') THEN 'ENROLLED' ELSE status END, "
                    + "enrolled_at = COALESCE(enrolled_at, CURDATE()) WHERE sn = ?", lv, classSn, studentSn);
        } else {
            jdbc.update("UPDATE lms_student SET level_code = ? WHERE sn = ?", lv, studentSn);
        }
        jdbc.update("UPDATE lms_diagnosis SET status = 'CONFIRMED', recommend_level = ?, confirmed_class_sn = ?, confirmed_by = ?, confirmed_at = NOW() WHERE sn = ?", lv, classSn, actor, sn);
        log.info("diagnosis {} confirmed by {}: level {}, class {}", sn, actor, lv, classSn);
        return detail(sn);
    }

    // ------------------------------------------------------------------ helpers

    private static BigDecimal toDecimal(Object o) {
        if (o instanceof BigDecimal b) {
            return b;
        }
        if (o instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        try {
            return new BigDecimal(String.valueOf(o));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private String toJson(Object o) {
        try {
            return json.writeValueAsString(o);
        } catch (JacksonException e) {
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Object> fromJson(String s) {
        try {
            return json.readValue(s, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception e) {
            return null;
        }
    }

    private List<Map<String, Object>> fromJsonList(String s) {
        try {
            return json.readValue(s, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }
}
