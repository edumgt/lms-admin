package com.kh.lms.homework;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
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
import com.kh.lms.role.TeacherScope;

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
            + "a.submitted_at AS submittedAt, a.answers AS answersJson, a.score, a.max_score AS maxScore, h.title AS homeworkTitle, h.area_code AS areaCode, h.status AS homeworkStatus, s.name AS studentName, m.id AS onlineId, s.grade AS studentGrade, s.class_sn AS studentClassSn, "
            + "c.name AS className, f.sn AS feedbackSn, f.status AS feedbackStatus, f.draft_text AS feedbackDraft, f.final_text AS feedbackFinal, f.reviewed_by AS feedbackReviewedBy, fj.status AS feedbackJobStatus";
    private static final String ASSIGN_FROM = " FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn JOIN lms_student s ON s.sn = a.student_sn "
            + "LEFT JOIN wiz_member m ON m.id = s.userid LEFT JOIN lms_class c ON c.sn = COALESCE(a.class_sn, s.class_sn) LEFT JOIN lms_homework_feedback f ON f.assignment_sn = a.sn LEFT JOIN lms_ai_job fj ON fj.sn = f.ai_job_sn";

    /**
     * 강사가 볼 수 있는 문항 세트 (별칭 h, 바인드 변수 3개 = 강사 userid × 3):
     * 본인이 만든 것, 강사가 만들어 승인된 공용 세트(학생 정보 없음), 담당 반 학생에게 배포된 것, 담당 반 학생의 진단으로 만든 AI 세트.
     */
    private static final String HW_VISIBLE = "(h.created_by = ? OR (h.source = 'TEACHER' AND h.status = 'APPROVED') "
            + "OR EXISTS (SELECT 1 FROM lms_homework_assignment va JOIN lms_student s ON s.sn = va.student_sn WHERE va.homework_sn = h.sn AND " + TeacherScope.STUDENT + ") "
            + "OR EXISTS (SELECT 1 FROM lms_diagnosis vd JOIN lms_student s ON s.sn = vd.student_sn WHERE vd.sn = h.diagnosis_sn AND " + TeacherScope.STUDENT + "))";
    /** 강사가 고치거나 승인할 수 있는 세트: 본인이 만든 것과 담당 반 학생의 AI 세트 (바인드 변수 2개). */
    private static final String HW_EDITABLE = "(h.created_by = ? OR EXISTS (SELECT 1 FROM lms_diagnosis vd JOIN lms_student s ON s.sn = vd.student_sn WHERE vd.sn = h.diagnosis_sn AND " + TeacherScope.STUDENT + "))";

    private final JdbcTemplate jdbc;
    private final AiJobService aiJobs;
    private final ObjectMapper json;
    private final com.kh.lms.report.NotificationService notifications;
    private final int overdueNotifyDays;

    public HomeworkService(JdbcTemplate jdbc, AiJobService aiJobs, ObjectMapper json, com.kh.lms.report.NotificationService notifications,
            @org.springframework.beans.factory.annotation.Value("${app.homework.overdue-notify-days:7}") int overdueNotifyDays) {
        this.notifications = notifications;
        this.overdueNotifyDays = overdueNotifyDays;
        this.jdbc = jdbc;
        this.aiJobs = aiJobs;
        this.json = json;
    }

    // ------------------------------------------------------------------ 문항 세트

    /** @param teacher 강사 userid 면 {@link #HW_VISIBLE} 범위만, null 이면 전체 */
    public Map<String, Object> list(String status, String source, String q, int page, int size, String teacher) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacher != null) {
            where.append(" AND ").append(HW_VISIBLE);
            args.addAll(List.of(teacher, teacher, teacher));
        }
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
        int safeSize = Math.max(1, Math.min(size, 100));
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

    /** @param teacher 강사 userid 면 볼 수 있는 세트·담당 반 학생의 배포 건만 집계, null 이면 전체 */
    public Map<String, Object> stats(String teacher) {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> by = new LinkedHashMap<>();
        by.put("DRAFT", 0);
        by.put("APPROVED", 0);
        String hwScope = teacher == null ? "1=1" : HW_VISIBLE;
        Object[] hwArgs = teacher == null ? new Object[0] : new Object[] { teacher, teacher, teacher };
        for (Map<String, Object> r : jdbc.queryForList("SELECT h.status, COUNT(*) AS cnt FROM lms_homework h WHERE " + hwScope + " GROUP BY h.status", hwArgs)) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        out.put("byStatus", by);
        String scope = teacher == null ? "1=1" : String.format(TeacherScope.STUDENT_SN_IN, "a.student_sn");
        Object[] args = teacher == null ? new Object[0] : new Object[] { teacher };
        out.put("toReview", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_assignment a WHERE a.status = 'SUBMITTED' AND " + scope, Integer.class, args));
        out.put("overdue", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_assignment a WHERE a.status = 'ASSIGNED' AND a.due_at < NOW() AND " + scope, Integer.class, args));
        out.put("feedbackDraft", jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_feedback f JOIN lms_homework_assignment a ON a.sn = f.assignment_sn "
                + "WHERE f.status = 'DRAFT' AND f.draft_text IS NOT NULL AND " + scope, Integer.class, args));
        return out;
    }

    /** 강사가 이 문항 세트를 볼 수(edit=false) / 고칠 수(edit=true) 있는지. teacher 가 null 이면 통과, 범위 밖은 403. */
    public void requireHomeworkAccess(long sn, String teacher, boolean edit) {
        if (teacher == null) {
            return;
        }
        Object[] args = edit ? new Object[] { sn, teacher, teacher } : new Object[] { sn, teacher, teacher, teacher };
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework h WHERE h.sn = ? AND " + (edit ? HW_EDITABLE : HW_VISIBLE), Integer.class, args);
        if (n == null || n == 0) {
            if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework WHERE sn = ?", Integer.class, sn) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다.");
            }
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, edit ? "본인이 만든 숙제나 담당 반 학생의 AI 숙제만 수정·승인할 수 있습니다." : "담당 반과 관련 없는 숙제입니다.");
        }
    }

    /** 진단서의 학생 (AI 숙제 요청 권한 확인용). 없으면 null. */
    public Long diagnosisStudent(long diagnosisSn) {
        List<Long> rows = jdbc.queryForList("SELECT student_sn FROM lms_diagnosis WHERE sn = ?", Long.class, diagnosisSn);
        return rows.isEmpty() ? null : rows.get(0);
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
        return detail(sn, null);
    }

    /** @param teacher 강사 userid 면 배포 현황을 담당 반 학생으로 좁힌다 (세트 접근 권한은 requireHomeworkAccess 로 따로 확인) */
    public Map<String, Object> detail(long sn, String teacher) {
        Map<String, Object> h = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "숙제가 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(h);
        List<Map<String, Object>> assigns = teacher == null
                ? jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + " WHERE a.homework_sn = ? ORDER BY c.name, s.name", sn)
                : jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + " WHERE a.homework_sn = ? AND " + TeacherScope.STUDENT + " ORDER BY c.name, s.name", sn, teacher);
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
            // 서술형·논술(ESSAY)은 보기·정답 없이 강사가 첨삭한다. explanation 은 채점 기준·모범 답안으로 쓴다.
            boolean essay = "ESSAY".equalsIgnoreCase(String.valueOf(r.get("type")));
            if (essay) {
                choices.clear();
            }
            m.put("type", essay ? "ESSAY" : choices.isEmpty() ? "TEXT" : "MCQ");
            m.put("question", q.length() > 2000 ? q.substring(0, 2000) : q);
            m.put("choices", choices);
            m.put("answer", essay || r.get("answer") == null || String.valueOf(r.get("answer")).isBlank() ? null : String.valueOf(r.get("answer")).strip());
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

    /** @param teacher 강사 userid 면 담당 반 학생의 배포 건만, null 이면 전체 */
    public Map<String, Object> listAssignments(Long studentSn, Long classSn, String status, Long homeworkSn, int page, int size, String teacher) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacher != null) {
            where.append(" AND ").append(TeacherScope.STUDENT);
            args.add(teacher);
        }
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
        int safeSize = Math.max(1, Math.min(size, 100));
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
        a.put("files", LmsRows.normalize(jdbc.queryForList("SELECT sn, role, parent_sn AS parentSn, file_name AS fileName, content_type AS contentType, size_bytes AS sizeBytes, "
                + "uploaded_by AS uploadedBy, uploaded_at AS uploadedAt FROM lms_homework_file WHERE assignment_sn = ? ORDER BY sn", sn)));
        a.put("corrections", LmsRows.normalize(jdbc.queryForList("SELECT target_type AS targetType, target_no AS targetNo, corrected_text AS correctedText, comment, score, "
                + "corrected_by AS correctedBy, corrected_at AS correctedAt FROM lms_homework_correction WHERE assignment_sn = ? ORDER BY target_type DESC, target_no", sn)));
        return a;
    }

    // ------------------------------------------------------------------ 첨부파일 · 첨삭

    public static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    public static final List<String> FILE_EXTENSIONS = List.of("pdf", "jpg", "jpeg", "png", "gif", "webp", "doc", "docx", "hwp", "hwpx", "ppt", "pptx", "xls", "xlsx", "txt");

    /** 파일 한 건(본문 포함). 다른 배포 건의 파일 번호로는 열 수 없다. */
    public Map<String, Object> file(long assignmentSn, long fileSn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT file_name AS fileName, content_type AS contentType, data FROM lms_homework_file WHERE sn = ? AND assignment_sn = ?", fileSn, assignmentSn);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "파일이 없습니다.");
        }
        return rows.get(0);
    }

    /** 제출됐고 아직 완료(피드백 발행)되지 않은 숙제만 첨삭할 수 있다. */
    private void requireCorrectable(Map<String, Object> a) {
        if ("ASSIGNED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "아직 제출되지 않은 숙제입니다.");
        }
        if ("COMPLETED".equals(a.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "피드백이 발행되어 완료된 숙제는 첨삭을 바꿀 수 없습니다.");
        }
    }

    /** 강사 첨삭본 파일 올리기. parentSn 을 주면 그 학생 제출 파일을 첨삭한 파일로 묶인다. */
    @Transactional
    public Map<String, Object> addCorrectionFile(long assignmentSn, Long parentSn, String fileName, String contentType, byte[] data, String actor) {
        requireCorrectable(assignment(assignmentSn));
        String name = fileName == null ? "" : fileName.replaceAll("[\\\\/\\r\\n\\t\"]", "_").strip();
        int dot = name.lastIndexOf('.');
        if (name.isEmpty() || !FILE_EXTENSIONS.contains(dot < 0 ? "" : name.substring(dot + 1).toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "올릴 수 없는 파일 형식입니다. (" + String.join(", ", FILE_EXTENSIONS) + ")");
        }
        if (data == null || data.length == 0 || data.length > MAX_FILE_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "파일은 10MB 이하만 올릴 수 있습니다.");
        }
        if (parentSn != null) {
            Integer ok = jdbc.queryForObject("SELECT COUNT(*) FROM lms_homework_file WHERE sn = ? AND assignment_sn = ? AND role = 'SUBMISSION'", Integer.class, parentSn, assignmentSn);
            if (ok == null || ok == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "첨삭 대상 파일이 이 숙제의 제출 파일이 아닙니다.");
            }
        }
        jdbc.update("INSERT INTO lms_homework_file (assignment_sn, role, parent_sn, file_name, content_type, size_bytes, data, uploaded_by) VALUES (?, 'CORRECTION', ?, ?, ?, ?, ?, ?)",
                assignmentSn, parentSn, name.length() > 200 ? name.substring(name.length() - 200) : name, contentType == null || contentType.isBlank() ? "application/octet-stream" : contentType, data.length, data, actor);
        log.info("assignment {} correction file added by {} ({} bytes)", assignmentSn, actor, data.length);
        return assignment(assignmentSn);
    }

    @Transactional
    public Map<String, Object> deleteCorrectionFile(long assignmentSn, long fileSn, String actor) {
        requireCorrectable(assignment(assignmentSn));
        int n = jdbc.update("DELETE FROM lms_homework_file WHERE sn = ? AND assignment_sn = ? AND role = 'CORRECTION'", fileSn, assignmentSn);
        if (n == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "지울 첨삭 파일이 없습니다. (학생 제출 파일은 지울 수 없습니다)");
        }
        log.info("assignment {} correction file {} deleted by {}", assignmentSn, fileSn, actor);
        return assignment(assignmentSn);
    }

    /**
     * 첨삭 저장. targetType ITEM 은 문항 번호(서술형·논술 답안), FILE 은 학생 제출 파일 번호가 대상이다.
     * 첨삭본·코멘트·점수가 모두 비면 그 첨삭을 지운다.
     */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> saveCorrection(long assignmentSn, Map<String, Object> b, String actor) {
        Map<String, Object> a = assignment(assignmentSn);
        requireCorrectable(a);
        String type = upper(req(b.get("targetType"), "첨삭 대상", 10));
        if (b.get("targetNo") == null || !String.valueOf(b.get("targetNo")).matches("\\d+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "첨삭 대상 번호가 필요합니다.");
        }
        long no = Long.parseLong(String.valueOf(b.get("targetNo")));
        if ("ITEM".equals(type)) {
            if (((List<Map<String, Object>>) a.get("items")).stream().noneMatch(i -> ((Number) i.get("no")).longValue() == no)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "없는 문항입니다.");
            }
        } else if ("FILE".equals(type)) {
            if (((List<Map<String, Object>>) a.get("files")).stream().noneMatch(f -> ((Number) f.get("sn")).longValue() == no && "SUBMISSION".equals(f.get("role")))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이 숙제의 제출 파일이 아닙니다.");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "첨삭 대상은 ITEM 또는 FILE 입니다.");
        }
        String text = opt(b.get("correctedText"), "첨삭본", 20000);
        String comment = opt(b.get("comment"), "코멘트", 4000);
        BigDecimal score = null;
        if (b.get("score") != null && !String.valueOf(b.get("score")).isBlank()) {
            try {
                score = new BigDecimal(String.valueOf(b.get("score"))).setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "점수는 숫자로 입력하세요.");
            }
            if (score.signum() < 0 || score.compareTo(BigDecimal.valueOf(1000)) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "점수 범위를 확인하세요.");
            }
        }
        if (text == null && comment == null && score == null) {
            jdbc.update("DELETE FROM lms_homework_correction WHERE assignment_sn = ? AND target_type = ? AND target_no = ?", assignmentSn, type, no);
        } else {
            jdbc.update("INSERT INTO lms_homework_correction (assignment_sn, target_type, target_no, corrected_text, comment, score, corrected_by, corrected_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW()) "
                    + "ON DUPLICATE KEY UPDATE corrected_text = VALUES(corrected_text), comment = VALUES(comment), score = VALUES(score), corrected_by = VALUES(corrected_by), corrected_at = NOW()",
                    assignmentSn, type, no, text, comment, score, actor);
        }
        log.info("assignment {} correction {} {} saved by {}", assignmentSn, type, no, actor);
        return assignment(assignmentSn);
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
        // 서술형·논술처럼 문항 수와 만점이 다른 숙제는 강사가 만점을 직접 정한다. 비우면 기존 만점을 유지한다.
        BigDecimal maxScore = b.get("maxScore") != null && !String.valueOf(b.get("maxScore")).isBlank() ? new BigDecimal(String.valueOf(b.get("maxScore"))).setScale(2, RoundingMode.HALF_UP) : null;
        if (maxScore != null && (maxScore.signum() <= 0 || score.compareTo(maxScore) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "만점은 0보다 크고 점수 이상이어야 합니다.");
        }
        jdbc.update("UPDATE lms_homework_assignment SET status = 'REVIEWED', answers = ?, score = ?, max_score = COALESCE(?, max_score) WHERE sn = ?", toJson(answers), score, maxScore, assignmentSn);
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

    // ------------------------------------------------------------------ 회차 숙제 (출석부 "이 회차 숙제" 탭)

    /** 회차 정보 + 이 회차가 맡는 기간: 수업일 0시 ~ 같은 반 다음 수업일 0시(없으면 7일 뒤). 이 기간에 반으로 배포된 숙제가 "이 회차 숙제"다. */
    private Map<String, Object> sessionWindow(long sessionSn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT x.sn, x.class_sn AS classSn, x.session_date AS sessionDate, x.homework_plan AS homeworkPlan, x.status, "
                + "(SELECT MIN(n.session_date) FROM lms_class_session n WHERE n.class_sn = x.class_sn AND n.session_date > x.session_date AND n.status <> 'CANCELLED') AS nextDate "
                + "FROM lms_class_session x WHERE x.sn = ?", sessionSn);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "회차가 없습니다.");
        }
        Map<String, Object> x = rows.get(0);
        LocalDate date = ((java.sql.Date) x.get("sessionDate")).toLocalDate();
        LocalDate next = x.get("nextDate") == null ? null : ((java.sql.Date) x.get("nextDate")).toLocalDate();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionSn", sessionSn);
        out.put("classSn", ((Number) x.get("classSn")).longValue());
        out.put("sessionDate", date);
        out.put("nextSessionDate", next);
        out.put("windowEnd", next == null ? date.plusDays(7) : next);
        out.put("homeworkPlan", x.get("homeworkPlan"));
        out.put("status", x.get("status"));
        return out;
    }

    /** 이 회차에 배포된 숙제(세트별 제출 현황 + 학생별 상태)와 숙제 계획. canAssign 은 오늘이 이 회차 기간 안일 때만 true. */
    public Map<String, Object> sessionHomework(long sessionSn) {
        Map<String, Object> w = sessionWindow(sessionSn);
        LocalDate date = (LocalDate) w.get("sessionDate");
        LocalDate end = (LocalDate) w.get("windowEnd");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + ASSIGN_COLUMNS + ASSIGN_FROM + " WHERE a.class_sn = ? AND a.assigned_at >= ? AND a.assigned_at < ? ORDER BY a.assigned_at, a.homework_sn, s.name",
                w.get("classSn"), date.atStartOfDay(), end.atStartOfDay());
        Map<Long, Map<String, Object>> sets = new LinkedHashMap<>();
        for (Map<String, Object> r : rows) {
            decorateAssignment(r);
            long hw = ((Number) r.get("homeworkSn")).longValue();
            Map<String, Object> set = sets.computeIfAbsent(hw, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("homeworkSn", k);
                m.put("title", r.get("homeworkTitle"));
                m.put("areaCode", r.get("areaCode"));
                m.put("assignedAt", r.get("assignedAt"));
                m.put("dueAt", r.get("dueAt"));
                m.put("assigned", 0);
                m.put("submitted", 0);
                m.put("reviewed", 0);
                m.put("students", new ArrayList<Map<String, Object>>());
                return m;
            });
            String st = String.valueOf(r.get("status"));
            set.merge("assigned", 1, (a, b) -> (Integer) a + 1);
            if (!"ASSIGNED".equals(st)) {
                set.merge("submitted", 1, (a, b) -> (Integer) a + 1);
            }
            if ("REVIEWED".equals(st) || "COMPLETED".equals(st)) {
                set.merge("reviewed", 1, (a, b) -> (Integer) a + 1);
            }
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("assignmentSn", r.get("sn"));
            s.put("studentSn", r.get("studentSn"));
            s.put("studentName", r.get("studentName"));
            s.put("onlineId", r.get("onlineId"));
            s.put("status", st);
            s.put("score", r.get("score"));
            s.put("maxScore", r.get("maxScore"));
            s.put("submittedAt", r.get("submittedAt"));
            ((List<Map<String, Object>>) set.get("students")).add(s);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionSn", sessionSn);
        out.put("classSn", w.get("classSn"));
        out.put("sessionDate", date.toString());
        out.put("nextSessionDate", w.get("nextSessionDate") == null ? null : w.get("nextSessionDate").toString());
        out.put("homeworkPlan", w.get("homeworkPlan"));
        LocalDate today = LocalDate.now();
        out.put("canAssign", !"CANCELLED".equals(w.get("status")) && !today.isBefore(date) && today.isBefore(end));
        out.put("defaultDueAt", end.atTime(9, 0).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        out.put("homeworks", new ArrayList<>(sets.values()));
        return out;
    }

    /** 이 회차의 숙제로 반 전체에 배포. 마감 기본값은 다음 수업일 09:00. 지난 회차·휴강 회차에는 배포할 수 없다(배포 시각으로 회차를 가리기 때문). */
    @Transactional
    public Map<String, Object> assignForSession(long sessionSn, long homeworkSn, String dueAt, String actor) {
        Map<String, Object> s = sessionHomework(sessionSn);
        if (!Boolean.TRUE.equals(s.get("canAssign"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "수업일부터 다음 수업 전까지만 이 회차 숙제로 배포할 수 있습니다. 지난 회차는 숙제 화면에서 배포하세요.");
        }
        int n = assign(homeworkSn, ((Number) s.get("classSn")).longValue(), null, dueAt == null || dueAt.isBlank() ? String.valueOf(s.get("defaultDueAt")) : dueAt, actor);
        Map<String, Object> out = sessionHomework(sessionSn);
        out.put("assigned", n);
        return out;
    }

    // ------------------------------------------------------------------ 마감 지남 알림

    /**
     * 마감이 지났는데 제출하지 않은 숙제를 보호자에게 알린다 (알림톡 어댑터, 템플릿 HOMEWORK_OVERDUE).
     * 배포 건당 한 번만 보내고(lms_notification 에 SENT 이력이 있으면 건너뜀), 재원생·수신 동의 보호자만, 최근 N일 안에 마감된 건만 대상이다.
     * @param teacher 강사 userid 면 담당 반 학생만, null 이면 전체
     * @return {sent, skipped(수신 거부·연락처 없음), failed}
     */
    public Map<String, Object> notifyOverdue(String teacher, String actor) {
        String sql = "SELECT a.sn, a.student_sn AS studentSn, a.due_at AS dueAt, h.title, s.name, g.phone, g.alimtalk_optin AS optin "
                + "FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn JOIN lms_student s ON s.sn = a.student_sn LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn "
                + "WHERE a.status = 'ASSIGNED' AND a.due_at IS NOT NULL AND a.due_at < NOW() AND a.due_at >= NOW() - INTERVAL ? DAY AND s.status = 'ENROLLED' "
                + "AND NOT EXISTS (SELECT 1 FROM lms_notification n WHERE n.template_code = 'HOMEWORK_OVERDUE' AND n.student_sn = a.student_sn AND n.status = 'SENT' "
                + "AND JSON_VALUE(n.payload, '$.assignmentSn') = a.sn)"
                + (teacher == null ? "" : " AND " + TeacherScope.STUDENT) + " ORDER BY a.due_at LIMIT 200";
        List<Map<String, Object>> rows = teacher == null ? jdbc.queryForList(sql, overdueNotifyDays) : jdbc.queryForList(sql, overdueNotifyDays, teacher);
        int sent = 0;
        int skipped = 0;
        int failed = 0;
        for (Map<String, Object> r : LmsRows.normalize(rows)) {
            String phone = (String) r.get("phone");
            if (phone == null || "N".equals(r.get("optin"))) {
                skipped++;
                continue;
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("assignmentSn", r.get("sn"));
            payload.put("studentName", r.get("name"));
            payload.put("homeworkTitle", r.get("title"));
            payload.put("dueAt", r.get("dueAt"));
            try {
                notifications.send(((Number) r.get("studentSn")).longValue(), null, phone, "HOMEWORK_OVERDUE", payload);
                sent++;
            } catch (RuntimeException e) {
                failed++;
                log.warn("overdue notice for assignment {} failed: {}", r.get("sn"), e.getMessage());
            }
        }
        if (sent + failed > 0) {
            log.info("homework overdue notices by {}: sent {}, skipped {}, failed {}", actor, sent, skipped, failed);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sent", sent);
        out.put("skipped", skipped);
        out.put("failed", failed);
        return out;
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
