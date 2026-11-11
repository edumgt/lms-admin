package com.kh.lms.homework;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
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

import com.kh.lms.LmsRows;
import com.kh.lms.ai.AiJobService;
import com.kh.lms.ai.AiJobType;
import com.kh.lms.role.LmsRole;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * 숙제(lms_homework 문항 세트) · 배포/제출(lms_homework_assignment) · 오답 피드백(lms_homework_feedback) — 요구사항 2-4/2-6, 5단계.
 * 문항 세트는 강사가 직접 만들거나(APPROVED) AI 가 진단 취약 영역으로 생성(DRAFT → 강사 확인 후 APPROVED). 채점은 코드(정답 비교), 피드백 문구만 AI 초안 → 강사 확정.
 */
@Service
public class HomeworkService {

    private static final Logger log = LoggerFactory.getLogger(HomeworkService.class);
    public static final List<String> ASSIGN_STATUS = List.of("ASSIGNED", "SUBMITTED", "REVIEWED", "COMPLETED");
    private static final TypeReference<LinkedHashMap<String, Object>> MAP = new TypeReference<>() {
    };
    private static final TypeReference<List<Map<String, Object>>> LIST = new TypeReference<>() {
    };
    private static final String HW_COLUMNS = "h.sn, h.title, h.source, h.ai_job_sn AS aiJobSn, h.diagnosis_sn AS diagnosisSn, h.area_code AS areaCode, h.status, h.created_by AS createdBy, h.created_at AS createdAt, h.updated_at AS updatedAt, "
            + "j.status AS aiJobStatus, "
            + "(SELECT COUNT(*) FROM lms_homework_assignment a WHERE a.homework_sn = h.sn) AS assignedCount, "
            + "(SELECT COUNT(*) FROM lms_homework_assignment a WHERE a.homework_sn = h.sn AND a.status IN ('SUBMITTED','REVIEWED','COMPLETED')) AS submittedCount, "
            + "(SELECT COUNT(*) FROM lms_homework_assignment a WHERE a.homework_sn = h.sn AND a.status IN ('REVIEWED','COMPLETED')) AS reviewedCount, "
            + "(SELECT s.name FROM lms_diagnosis d JOIN lms_student s ON s.sn = d.student_sn WHERE d.sn = h.diagnosis_sn) AS diagnosisStudentName";
    private static final String ASSIGN_COLUMNS = "a.sn, a.homework_sn AS homeworkSn, a.student_sn AS studentSn, a.class_sn AS classSn, a.assigned_by AS assignedBy, a.assigned_at AS assignedAt, a.due_at AS dueAt, a.status, "
            + "a.submitted_at AS submittedAt, a.answers AS answersJson, a.score, a.max_score AS maxScore, h.title AS homeworkTitle, h.area_code AS areaCode, h.status AS homeworkStatus, s.name AS studentName, s.grade AS studentGrade, s.class_sn AS studentClassSn, "
            + "c.name AS className, f.sn AS feedbackSn, f.status AS feedbackStatus, f.draft_text AS feedbackDraft, f.final_text AS feedbackFinal, f.reviewed_by AS feedbackReviewedBy, fj.status AS feedbackJobStatus";
    private static final String ASSIGN_FROM = " FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn JOIN lms_student s ON s.sn = a.student_sn "
            + "LEFT JOIN lms_class c ON c.sn = COALESCE(a.class_sn, s.class_sn) LEFT JOIN lms_homework_feedback f ON f.assignment_sn = a.sn LEFT JOIN lms_ai_job fj ON fj.sn = f.ai_job_sn";

    private final JdbcTemplate jdbc;
    private final AiJobService aiJobs;
    private final ObjectMapper json;

    public HomeworkService(JdbcTemplate jdbc, AiJobService aiJobs, ObjectMapper json) {
        this.jdbc = jdbc;
        this.aiJobs = aiJobs;
        this.json = json;
    }

    // ------------------------------------------------------------------ 문항 세트

    public Map<String, Object> list(String status, String source, String q, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (notBlank(status)) {
            where.append(" AND h.status = ?");
            args.add(status.toUpperCase());
        }
        if (notBlank(source)) {
            where.append(" AND h.source = ?");
            args.add(source.toUpperCase());
        }
        if (notBlank(q)) {
            where.append(" AND h.title LIKE ?");
            args.add("%" + q.strip() + "%");
        }
        int safeSize = Math.max(5, Math.min(size, 100));
        int safePage = Math.max(1, page);
        String from = " FROM lms_homework h LEFT JOIN lms_ai_job j ON j.sn = h.ai_job_sn";
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + from + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + HW_COLUMNS + ", (SELECT JSON_LENGTH(JSON_EXTRACT(h2.content, '$.items')) FROM lms_homework h2 WHERE h2.sn = h.sn) AS itemCount"
                + from + where + " ORDER BY h.created_at DESC, h.sn DESC LIMIT ? OFFSET ?", args.toArray());
        LmsRows.normalize(items);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    public Map<String, Object> stats() {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> by = new LinkedHashMap<>();
        by.put("DRAFT", 0);
        by.put("APPROVED", 0);
        for (Map<String, Object> r : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_homework GROUP BY status")) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        out.put("byStatus", by);
        out.put("toReview", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_assignment WHERE status = 'SUBMITTED'", Integer.class));
        out.put("overdue", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_assignment WHERE status = 'ASSIGNED' AND due_at < NOW()", Integer.class));
        out.put("feedbackDraft", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_feedback WHERE status = 'DRAFT' AND draft_text IS NOT NULL", Integer.class));
        return out;
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + HW_COLUMNS + ", h.content FROM lms_homework h LEFT JOIN lms_ai_job j ON j.sn = h.ai_job_sn WHERE h.sn = ?", sn);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> h = LmsRows.normalize(rows.get(0));
        h.put("items", items(String.valueOf(h.remove("content"))));
        return Optional.of(h);
    }

    public Map<String, Object> detail(long sn) {
        Map<String, Object> h = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(h);
        List<Map<String, Object>> assigns = jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + " WHERE a.homework_sn = ? ORDER BY c.name, s.name", sn);
        assigns.forEach(this::decorateAssignment);
        out.put("assignments", assigns);
        return out;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> items(String content) {
        try {
            Map<String, Object> m = json.readValue(content, MAP);
            Object it = m.get("items");
            return it instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }

    /** 문항 정규화: no 재부여, question 필수, choices 는 문자열 배열(없으면 주관식), answer 선택. */
    static List<Map<String, Object>> normalizeItems(List<Map<String, Object>> raw) {
        if (raw == null) {
            return List.of();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        int no = 0;
        for (Map<String, Object> r : raw) {
            String q = r.get("question") == null ? "" : String.valueOf(r.get("question")).strip();
            if (q.isEmpty()) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("no", ++no);
            List<String> choices = new ArrayList<>();
            if (r.get("choices") instanceof List<?> l) {
                for (Object c : l) {
                    if (c != null && !String.valueOf(c).isBlank()) {
                        choices.add(String.valueOf(c).strip());
                    }
                }
            }
            m.put("type", choices.isEmpty() ? "TEXT" : "MCQ");
            m.put("question", q.length() > 2000 ? q.substring(0, 2000) : q);
            m.put("choices", choices);
            m.put("answer", r.get("answer") == null || String.valueOf(r.get("answer")).isBlank() ? null : String.valueOf(r.get("answer")).strip());
            if (r.get("explanation") != null && !String.valueOf(r.get("explanation")).isBlank()) {
                m.put("explanation", String.valueOf(r.get("explanation")).strip());
            }
            out.add(m);
        }
        return out;
    }

    @Transactional
    public Map<String, Object> create(String title, String areaCode, List<Map<String, Object>> rawItems, String actor) {
        String t = req(title, "제목", 200);
        List<Map<String, Object>> items = normalizeItems(rawItems);
        if (items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문항이 하나 이상 필요합니다.");
        }
        jdbc.update("INSERT INTO lms_homework (title, source, area_code, content, status, created_by) VALUES (?, 'TEACHER', ?, ?, 'APPROVED', ?)",
                t, upper(opt(areaCode, "영역", 20)), toJson(Map.of("items", items)), actor);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        log.info("homework {} created by {} ({} items)", sn, actor, items.size());
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> update(long sn, Map<String, Object> b, String actor) {
        Map<String, Object> h = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다."));
        Integer submitted = jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_assignment WHERE homework_sn = ? AND status <> 'ASSIGNED'", Integer.class, sn);
        if (submitted > 0 && b.containsKey("items")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "제출된 답안이 있어 문항을 바꿀 수 없습니다. 새 숙제로 만드세요.");
        }
        String title = b.containsKey("title") ? req(b.get("title"), "제목", 200) : (String) h.get("title");
        String area = b.containsKey("areaCode") ? upper(opt(b.get("areaCode"), "영역", 20)) : (String) h.get("areaCode");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = b.containsKey("items") ? normalizeItems((List<Map<String, Object>>) b.get("items")) : (List<Map<String, Object>>) h.get("items");
        if (items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문항이 하나 이상 필요합니다.");
        }
        jdbc.update("UPDATE lms_homework SET title = ?, area_code = ?, content = ? WHERE sn = ?", title, area, toJson(Map.of("items", items)), sn);
        log.info("homework {} updated by {}", sn, actor);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> approve(long sn, String actor) {
        Map<String, Object> h = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다."));
        if (((List<?>) h.get("items")).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "문항이 비어 있어 승인할 수 없습니다. (AI 생성 중이면 잠시 후)");
        }
        jdbc.update("UPDATE lms_homework SET status = 'APPROVED' WHERE sn = ?", sn);
        log.info("homework {} approved by {}", sn, actor);
        return detail(sn);
    }

    /** AI 보충 숙제: 진단서(또는 학생)의 취약 영역으로 문항 생성 요청. 결과는 HomeworkResultHandler 가 content 에 쓴다. */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> generateAi(Long diagnosisSn, Long studentSn, String areaCode, int count, String actor) {
        Map<String, Object> diag = null;
        if (diagnosisSn != null) {
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT sn, student_sn, weak_areas, recommend_level FROM lms_diagnosis WHERE sn = ?", diagnosisSn);
            if (rows.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "진단서가 없습니다.");
            }
            diag = rows.get(0);
            studentSn = ((Number) diag.get("student_sn")).longValue();
        } else if (studentSn != null) {
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT sn, student_sn, weak_areas, recommend_level FROM lms_diagnosis WHERE student_sn = ? ORDER BY sn DESC LIMIT 1", studentSn);
            diag = rows.isEmpty() ? null : rows.get(0);
            if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_student WHERE sn = ?", Integer.class, studentSn) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다.");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "diagnosisSn 또는 studentSn 이 필요합니다.");
        }
        List<String> weak = new ArrayList<>();
        if (notBlank(areaCode)) {
            weak.add(areaCode.toUpperCase());
        } else if (diag != null && diag.get("weak_areas") != null) {
            try {
                for (Map<String, Object> w : json.readValue(String.valueOf(diag.get("weak_areas")), LIST)) {
                    if (!"A".equals(w.get("level"))) {
                        weak.add(String.valueOf(w.get("area")));
                    }
                }
            } catch (JacksonException e) {
                // ignore
            }
        }
        if (weak.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "취약 영역이 없습니다. areaCode 를 지정하세요.");
        }
        int n = Math.max(1, Math.min(count, 30));
        String name = jdbc.queryForObject("SELECT name FROM lms_student WHERE sn = ?", String.class, studentSn);
        String title = "[AI 보충] " + name + " · " + weak.stream().map(LmsRows::areaLabel).reduce((a, b) -> a + "·" + b).orElse("") + " " + n + "문항";
        jdbc.update("INSERT INTO lms_homework (title, source, diagnosis_sn, area_code, content, status, created_by) VALUES (?, 'AI', ?, ?, ?, 'DRAFT', ?)",
                title, diag == null ? null : diag.get("sn"), weak.size() == 1 ? weak.get(0) : null, toJson(Map.of("items", List.of())), actor);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("studentId", studentSn);
        input.put("weakAreas", weak);
        input.put("count", n);
        input.put("level", diag == null ? null : diag.get("recommend_level"));
        long jobSn = aiJobs.enqueue(AiJobType.HOMEWORK, studentSn, "lms_homework", sn, input, actor);
        jdbc.update("UPDATE lms_homework SET ai_job_sn = ? WHERE sn = ?", jobSn, sn);
        log.info("homework {} (AI) requested by {} for student {} areas {}", sn, actor, studentSn, weak);
        return detail(sn);
    }

    // ------------------------------------------------------------------ 배포

    /** 반 전체(현재 소속) 또는 지정 학생에게 배포. 이미 배포된 학생은 건너뛴다. @return 새로 배포한 수 */
    @Transactional
    public int assign(long sn, Long classSn, List<Long> studentSns, String dueAt, String actor) {
        Map<String, Object> h = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다."));
        if (!"APPROVED".equals(h.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인(APPROVED)된 숙제만 배포할 수 있습니다.");
        }
        LocalDateTime due = parseDateTime(dueAt);
        List<Long> targets = new ArrayList<>();
        if (classSn != null) {
            targets.addAll(jdbc.queryForList("SELECT student_sn FROM lms_class_student WHERE class_sn = ? AND left_at IS NULL", Long.class, classSn));
        }
        if (studentSns != null) {
            for (Long s : studentSns) {
                if (s != null && !targets.contains(s)) {
                    targets.add(s);
                }
            }
        }
        if (targets.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "배포 대상이 없습니다 (반에 학생이 없거나 studentSns 가 비었습니다).");
        }
        int max = ((List<?>) h.get("items")).size();
        int created = 0;
        for (Long s : targets) {
            int n = jdbc.update("INSERT IGNORE INTO lms_homework_assignment (homework_sn, student_sn, class_sn, assigned_by, due_at, status, max_score) VALUES (?, ?, ?, ?, ?, 'ASSIGNED', ?)",
                    sn, s, classSn, actor, due, max);
            created += n;
        }
        log.info("homework {} assigned to {} student(s) by {} (class {})", sn, created, actor, classSn);
        return created;
    }

    public Map<String, Object> listAssignments(Long studentSn, Long classSn, String status, Long homeworkSn, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (studentSn != null) {
            where.append(" AND a.student_sn = ?");
            args.add(studentSn);
        }
        if (classSn != null) {
            where.append(" AND COALESCE(a.class_sn, s.class_sn) = ?");
            args.add(classSn);
        }
        if (homeworkSn != null) {
            where.append(" AND a.homework_sn = ?");
            args.add(homeworkSn);
        }
        if (notBlank(status)) {
            where.append(" AND a.status = ?");
            args.add(status.toUpperCase());
        }
        int safeSize = Math.max(5, Math.min(size, 100));
        int safePage = Math.max(1, page);
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + ASSIGN_FROM + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + where + " ORDER BY a.assigned_at DESC, a.sn DESC LIMIT ? OFFSET ?", args.toArray());
        items.forEach(this::decorateAssignment);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    public Map<String, Object> assignment(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + " WHERE a.sn = ?", sn);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "배포 건이 없습니다.");
        }
        Map<String, Object> a = decorateAssignment(rows.get(0));
        a.put("items", find(((Number) a.get("homeworkSn")).longValue()).map(h -> h.get("items")).orElse(List.of()));
        return a;
    }

    private Map<String, Object> decorateAssignment(Map<String, Object> row) {
        LmsRows.normalize(row);
        Object js = row.remove("answersJson");
        List<Map<String, Object>> answers = List.of();
        if (js != null) {
            try {
                answers = json.readValue(String.valueOf(js), LIST);
            } catch (JacksonException e) {
                // ignore
            }
        }
        row.put("answers", answers);
        return row;
    }

    /** 제출 (학생 화면 또는 운영자 대리 입력). 정답이 있는 문항은 코드로 채점한다. */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> submit(long assignmentSn, List<Map<String, Object>> rawAnswers, String actor) {
        Map<String, Object> a = assignment(assignmentSn);
        if (!"ASSIGNED".equals(a.get("status")) && !"SUBMITTED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 검토된 숙제입니다.");
        }
        List<Map<String, Object>> items = (List<Map<String, Object>>) a.get("items");
        Map<Integer, String> byNo = new LinkedHashMap<>();
        if (rawAnswers != null) {
            for (Map<String, Object> r : rawAnswers) {
                if (r.get("no") == null) {
                    continue;
                }
                byNo.put(((Number) r.get("no")).intValue(), r.get("answer") == null ? "" : String.valueOf(r.get("answer")).strip());
            }
        }
        List<Map<String, Object>> answers = new ArrayList<>();
        int gradable = 0;
        int correct = 0;
        for (Map<String, Object> it : items) {
            int no = ((Number) it.get("no")).intValue();
            String ans = byNo.getOrDefault(no, "");
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("no", no);
            m.put("answer", ans.isEmpty() ? null : ans);
            String key = it.get("answer") == null ? null : String.valueOf(it.get("answer")).strip();
            if (key != null && !key.isEmpty()) {
                gradable++;
                boolean ok = ans.equalsIgnoreCase(key) || matchesChoice(it, ans, key);
                m.put("correct", ok);
                if (ok) {
                    correct++;
                }
            } else {
                m.put("correct", null);
            }
            answers.add(m);
        }
        BigDecimal score = gradable == 0 ? null : BigDecimal.valueOf(correct);
        jdbc.update("UPDATE lms_homework_assignment SET status = 'SUBMITTED', submitted_at = NOW(), answers = ?, score = ?, max_score = ? WHERE sn = ?",
                toJson(answers), score, items.size(), assignmentSn);
        log.info("assignment {} submitted by {} ({}/{} auto-graded)", assignmentSn, actor, correct, gradable);
        return assignment(assignmentSn);
    }

    /** 객관식: 정답이 보기 번호면 번호 비교, 보기 텍스트면 텍스트 비교. */
    @SuppressWarnings("unchecked")
    private static boolean matchesChoice(Map<String, Object> item, String ans, String key) {
        List<String> choices = item.get("choices") instanceof List<?> l ? (List<String>) l : List.of();
        if (choices.isEmpty()) {
            return false;
        }
        int ai = index(choices, ans);
        int ki = index(choices, key);
        return ai >= 0 && ai == ki;
    }

    private static int index(List<String> choices, String v) {
        if (v == null || v.isBlank()) {
            return -1;
        }
        if (v.matches("\\d+")) {
            int n = Integer.parseInt(v);
            return n >= 1 && n <= choices.size() ? n - 1 : -1;
        }
        if (v.length() == 1 && Character.isLetter(v.charAt(0))) {
            int n = Character.toUpperCase(v.charAt(0)) - 'A';
            if (n >= 0 && n < choices.size()) {
                return n;
            }
        }
        for (int i = 0; i < choices.size(); i++) {
            if (choices.get(i).equalsIgnoreCase(v)) {
                return i;
            }
        }
        return -1;
    }

    /** 강사 검토: 문항별 정오 수정(주관식 등) 및 점수 확정 → REVIEWED. */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> review(long assignmentSn, Map<String, Object> b, String actor) {
        Map<String, Object> a = assignment(assignmentSn);
        if ("ASSIGNED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "아직 제출되지 않은 숙제입니다.");
        }
        if ("COMPLETED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "피드백이 발행되어 완료된 숙제는 다시 검토할 수 없습니다.");
        }
        List<Map<String, Object>> answers = new ArrayList<>((List<Map<String, Object>>) a.get("answers"));
        if (b.get("corrects") instanceof Map<?, ?> cm) {
            for (Map<String, Object> m : answers) {
                Object v = cm.get(String.valueOf(m.get("no")));
                if (v != null) {
                    m.put("correct", Boolean.TRUE.equals(v) || "true".equalsIgnoreCase(String.valueOf(v)));
                }
            }
        }
        long correct = answers.stream().filter(m -> Boolean.TRUE.equals(m.get("correct"))).count();
        BigDecimal score = b.get("score") != null && !String.valueOf(b.get("score")).isBlank() ? new BigDecimal(String.valueOf(b.get("score"))).setScale(2, RoundingMode.HALF_UP) : BigDecimal.valueOf(correct);
        jdbc.update("UPDATE lms_homework_assignment SET status = 'REVIEWED', answers = ?, score = ? WHERE sn = ?", toJson(answers), score, assignmentSn);
        log.info("assignment {} reviewed by {} score {}", assignmentSn, actor, score);
        return assignment(assignmentSn);
    }

    // ------------------------------------------------------------------ 오답 피드백

    /** 오답 문항으로 AI 피드백 초안 요청. 기존 피드백이 있으면 새 작업으로 교체(확정본은 유지). */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> requestFeedback(long assignmentSn, String actor) {
        Map<String, Object> a = assignment(assignmentSn);
        if ("ASSIGNED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "제출된 숙제에만 피드백을 만들 수 있습니다.");
        }
        List<Map<String, Object>> items = (List<Map<String, Object>>) a.get("items");
        List<Map<String, Object>> wrong = new ArrayList<>();
        for (Map<String, Object> m : (List<Map<String, Object>>) a.get("answers")) {
            if (Boolean.FALSE.equals(m.get("correct"))) {
                int no = ((Number) m.get("no")).intValue();
                Map<String, Object> it = items.stream().filter(x -> ((Number) x.get("no")).intValue() == no).findFirst().orElse(Map.of());
                Map<String, Object> w = new LinkedHashMap<>();
                w.put("no", no);
                w.put("question", it.get("question"));
                w.put("answer", m.get("answer"));
                w.put("correctAnswer", it.get("answer"));
                wrong.add(w);
            }
        }
        if (wrong.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "오답이 없어 피드백이 필요 없습니다.");
        }
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("studentId", a.get("studentSn"));
        input.put("homeworkTitle", a.get("homeworkTitle"));
        input.put("areaCode", a.get("areaCode"));
        input.put("wrongItems", wrong);
        input.put("score", a.get("score"));
        input.put("maxScore", a.get("maxScore"));
        Object existing = a.get("feedbackSn");
        long feedbackSn;
        if (existing == null) {
            jdbc.update("INSERT INTO lms_homework_feedback (assignment_sn, status) VALUES (?, 'DRAFT')", assignmentSn);
            feedbackSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        } else {
            feedbackSn = ((Number) existing).longValue();
            if ("PUBLISHED".equals(a.get("feedbackStatus"))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 발행된 피드백입니다.");
            }
        }
        long jobSn = aiJobs.enqueue(AiJobType.FEEDBACK, ((Number) a.get("studentSn")).longValue(), "lms_homework_feedback", feedbackSn, input, actor);
        jdbc.update("UPDATE lms_homework_feedback SET ai_job_sn = ?, status = 'DRAFT' WHERE sn = ?", jobSn, feedbackSn);
        log.info("feedback {} requested for assignment {} by {} ({} wrong)", feedbackSn, assignmentSn, actor, wrong.size());
        return assignment(assignmentSn);
    }

    /** 강사 확정: final_text 저장 + APPROVED, publish=true 면 PUBLISHED(학생·학부모 열람) 및 배포 건 COMPLETED. */
    @Transactional
    public Map<String, Object> finalizeFeedback(long assignmentSn, String finalText, boolean publish, String actor) {
        Map<String, Object> a = assignment(assignmentSn);
        if (a.get("feedbackSn") == null) {
            if (finalText == null || finalText.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "피드백 내용이 필요합니다.");
            }
            jdbc.update("INSERT INTO lms_homework_feedback (assignment_sn, status) VALUES (?, 'DRAFT')", assignmentSn);
        }
        String text = finalText == null || finalText.isBlank() ? (String) a.get("feedbackDraft") : finalText.strip();
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "피드백 내용이 비어 있습니다 (AI 초안이 아직 없으면 잠시 후).");
        }
        if (text.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "피드백은 4000자 이내여야 합니다.");
        }
        jdbc.update("UPDATE lms_homework_feedback SET final_text = ?, status = ?, reviewed_by = ?, reviewed_at = NOW(), ai_job_sn = CASE WHEN ? THEN ai_job_sn ELSE ai_job_sn END WHERE assignment_sn = ?",
                text, publish ? "PUBLISHED" : "APPROVED", actor, publish, assignmentSn);
        if (publish) {
            jdbc.update("UPDATE lms_homework_assignment SET status = 'COMPLETED' WHERE sn = ? AND status IN ('SUBMITTED','REVIEWED')", assignmentSn);
        }
        log.info("feedback for assignment {} {} by {}", assignmentSn, publish ? "published" : "approved", actor);
        return assignment(assignmentSn);
    }

    /** 강사는 담당 반 학생의 숙제만. */
    public void requireStudentAccess(long studentSn, LmsRole role, String userid) {
        if (role != LmsRole.TEACHER) {
            return;
        }
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM lms_student s JOIN lms_class c ON c.sn = s.class_sn WHERE s.sn = ? AND c.teacher_userid = ?", Integer.class, studentSn, userid);
        if (n == null || n == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 반 학생이 아닙니다.");
        }
    }

    // ------------------------------------------------------------------ helpers

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String req(Object o, String label, int max) {
        String s = opt(o, label, max);
        if (s == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "은(는) 필수입니다.");
        }
        return s;
    }

    private static String opt(Object o, String label, int max) {
        if (o == null) {
            return null;
        }
        String s = String.valueOf(o).strip();
        if (s.isEmpty()) {
            return null;
        }
        if (s.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "은(는) " + max + "자 이내여야 합니다.");
        }
        return s;
    }

    private static String upper(String s) {
        return s == null ? null : s.toUpperCase();
    }

    static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String t = raw.strip().replace(' ', 'T');
        try {
            return LocalDateTime.parse(t.length() == 10 ? t + "T23:59:00" : t.length() == 16 ? t + ":00" : t);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "마감(dueAt) 형식이 올바르지 않습니다. (YYYY-MM-DD 또는 YYYY-MM-DDTHH:mm)");
        }
    }

    private String toJson(Object o) {
        try {
            return json.writeValueAsString(o);
        } catch (JacksonException e) {
            throw new IllegalStateException(e);
        }
    }
}
