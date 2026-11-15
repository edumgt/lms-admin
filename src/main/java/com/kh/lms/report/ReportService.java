package com.kh.lms.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.lms.role.TeacherScope;
import com.kh.lms.LmsRows;
import com.kh.lms.ai.AiJobService;
import com.kh.lms.ai.AiJobType;
import com.kh.lms.rule.RuleAssetService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * 학부모 리포트 (요구사항 2-5, HX-007). 수치(출결·성취도·숙제·오답·다음 과제)는 코드가 집계하고 AI 는 설명 문구 초안만 쓴다.
 * DRAFT(생성·AI 초안) → APPROVED(상담실장/대표 확정) → SENT(알림톡 링크 발송, lms-student /report/{view_token}).
 */
@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    public static final String TEMPLATE_CODE = "PARENT_REPORT";
    private static final TypeReference<LinkedHashMap<String, Object>> MAP = new TypeReference<>() {
    };
    private static final String COLUMNS = "r.sn, r.student_sn AS studentSn, r.period_from AS periodFrom, r.period_to AS periodTo, r.ai_job_sn AS aiJobSn, r.template_sn AS templateSn, r.metrics AS metricsJson, "
            + "r.draft_text AS draftText, r.final_text AS finalText, r.status, r.view_token AS viewToken, r.view_expires AS viewExpires, r.viewed_at AS viewedAt, r.approved_by AS approvedBy, r.approved_at AS approvedAt, "
            + "r.created_at AS createdAt, r.updated_at AS updatedAt, s.name AS studentName, s.grade AS studentGrade, s.level_code AS studentLevel, c.name AS className, "
            + "g.name AS guardianName, g.phone AS guardianPhone, g.alimtalk_optin AS alimtalkOptin, j.status AS aiJobStatus, "
            + "(SELECT COUNT(*) FROM lms_notification n WHERE n.report_sn = r.sn AND n.status = 'SENT') AS sentCount";
    private static final String FROM = " FROM lms_report r JOIN lms_student s ON s.sn = r.student_sn LEFT JOIN lms_class c ON c.sn = s.class_sn LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn LEFT JOIN lms_ai_job j ON j.sn = r.ai_job_sn";

    private final JdbcTemplate jdbc;
    private final AiJobService aiJobs;
    private final RuleAssetService rules;
    private final NotificationService notifications;
    private final ObjectMapper json;
    private final String studentBaseUrl;
    private final int viewDays;

    private final ReportPdfService pdfs;
    private final String pdfBaseUrl;

    public ReportService(JdbcTemplate jdbc, AiJobService aiJobs, RuleAssetService rules, NotificationService notifications, ObjectMapper json, ReportPdfService pdfs,
            @Value("${app.student.base-url:http://localhost:8081}") String studentBaseUrl, @Value("${app.report.view-days:30}") int viewDays,
            @Value("${app.report.pdf-base-url:http://localhost}") String pdfBaseUrl) {
        this.pdfs = pdfs;
        this.pdfBaseUrl = pdfBaseUrl.replaceAll("/+$", "");
        this.jdbc = jdbc;
        this.aiJobs = aiJobs;
        this.rules = rules;
        this.notifications = notifications;
        this.json = json;
        this.studentBaseUrl = studentBaseUrl.replaceAll("/+$", "");
        this.viewDays = viewDays;
    }

    public String viewUrl(String token) {
        return studentBaseUrl + "/report/" + token;
    }

    /** 알림톡에 붙이는 PDF 주소 (로그인 없이 열람 토큰으로 내려받는다). */
    public String pdfUrl(String token) {
        return pdfBaseUrl + "/api/public/reports/" + token + "/pdf";
    }

    // ------------------------------------------------------------------ PDF

    /** 한 달 전체(1일~말일)를 덮는 리포트는 월간 요약 양식으로 그린다. */
    static boolean isMonthly(LocalDate from, LocalDate to) {
        return from.getDayOfMonth() == 1 && to.equals(from.withDayOfMonth(from.lengthOfMonth()));
    }

    /** 리포트 PDF. 저장된 집계(생성 시점 스냅샷)를 그리고, 비교용 직전 기간과 월간 주차별 흐름만 추가로 집계한다. */
    public byte[] pdf(long sn) {
        Map<String, Object> r = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "리포트가 없습니다."));
        long studentSn = ((Number) r.get("studentSn")).longValue();
        LocalDate from = LocalDate.parse(String.valueOf(r.get("periodFrom")).substring(0, 10));
        LocalDate to = LocalDate.parse(String.valueOf(r.get("periodTo")).substring(0, 10));
        // 고도화 전 생성된 리포트도 PDF를 다시 열면 캘린더·문항별 정오답·성적 추이를 볼 수 있게 읽기 시점에 누락 부록만 보충한다.
        // 기존 요약 수치와 코멘트는 생성 당시 스냅샷을 그대로 유지한다.
        if (r.get("metrics") instanceof Map<?, ?> raw) {
            @SuppressWarnings("unchecked") Map<String, Object> stored = (Map<String, Object>) raw;
            Map<String, Object> current = buildMetrics(studentSn, from, to);
            if (!stored.containsKey("questionResults")) stored.put("questionResults", current.get("questionResults"));
            if (stored.get("achievement") instanceof Map<?, ?> a && current.get("achievement") instanceof Map<?, ?> now) {
                @SuppressWarnings("unchecked") Map<String, Object> achievement = (Map<String, Object>) a;
                if (!achievement.containsKey("trend")) achievement.put("trend", ((Map<?, ?>) now).get("trend"));
                if (!achievement.containsKey("courseTrend")) achievement.put("courseTrend", ((Map<?, ?>) now).get("courseTrend"));
            }
        }
        boolean monthly = isMonthly(from, to);
        LocalDate prevTo = from.minusDays(1);
        LocalDate prevFrom = monthly ? prevTo.withDayOfMonth(1) : from.minusDays(java.time.temporal.ChronoUnit.DAYS.between(from, to) + 1);
        Map<String, Object> previous = buildMetrics(studentSn, prevFrom, prevTo);
        List<ReportPdfService.Week> weeks = new ArrayList<>();
        if (monthly) {
            LocalDate start = from;
            int no = 1;
            while (!start.isAfter(to)) {
                LocalDate end = start.plusDays(7 - start.getDayOfWeek().getValue());   // 그 주 일요일
                if (end.isAfter(to)) {
                    end = to;
                }
                Map<String, Object> w = buildMetrics(studentSn, start, end);
                weeks.add(new ReportPdfService.Week(no++ + "주차 (" + start.getMonthValue() + "/" + start.getDayOfMonth() + "~" + end.getMonthValue() + "/" + end.getDayOfMonth() + ")",
                        dbl(((Map<?, ?>) w.get("attendance")).get("rate")), dbl(((Map<?, ?>) w.get("homework")).get("submitRate")), dbl(((Map<?, ?>) w.get("achievement")).get("overallPct"))));
                start = end.plusDays(1);
            }
        }
        return pdfs.render(r, previous, weeks);
    }

    /** 공개 PDF: 발송된 리포트만, 열람 기한 안에서. 토큰이 틀리거나 기한이 지나면 404 (존재 여부를 알려 주지 않는다). */
    public byte[] publicPdf(String token) {
        List<Long> rows = token == null || !token.matches("[0-9a-f]{32}") ? List.of()
                : jdbc.queryForList("SELECT sn FROM lms_report WHERE view_token = ? AND status = 'SENT' AND (view_expires IS NULL OR view_expires > NOW())", Long.class, token);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "리포트를 찾을 수 없거나 열람 기한이 지났습니다.");
        }
        return pdf(rows.get(0));
    }

    private static Double dbl(Object o) {
        return o instanceof Number n ? n.doubleValue() : null;
    }

    // ------------------------------------------------------------------ 집계 (코드)

    /** 기간 집계. 모든 수치는 여기서만 계산한다 (AI 는 재계산하지 않는다). */
    public Map<String, Object> buildMetrics(long studentSn, LocalDate from, LocalDate to) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("period", Map.of("from", from.toString(), "to", to.toString()));
        // 출결
        Map<String, Object> att = new LinkedHashMap<>();
        for (String k : List.of("PRESENT", "LATE", "ABSENT", "EXCUSED")) {
            att.put(k, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT a.status, COUNT(*) AS cnt FROM lms_attendance a JOIN lms_class_session x ON x.sn = a.session_sn WHERE a.student_sn = ? AND x.session_date BETWEEN ? AND ? GROUP BY a.status", studentSn, from, to)) {
            att.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        int sessions = att.values().stream().mapToInt(v -> (Integer) v).sum();
        att.put("sessions", sessions);
        att.put("rate", sessions == 0 ? null : pct(((Integer) att.get("PRESENT")) + ((Integer) att.get("LATE")), sessions));
        // PDF 부록과 보호자 화면에서 같은 출결 근거를 볼 수 있도록, 기간 내 회차를 함께 보존한다.
        att.put("records", LmsRows.normalize(jdbc.queryForList("SELECT x.session_date AS sessionDate, TIME_FORMAT(x.start_time, '%H:%i') AS startTime, TIME_FORMAT(x.end_time, '%H:%i') AS endTime, c.name AS className, x.topic, a.status, a.note, a.recorded_at AS recordedAt FROM lms_attendance a JOIN lms_class_session x ON x.sn = a.session_sn LEFT JOIN lms_class c ON c.sn = x.class_sn WHERE a.student_sn = ? AND x.session_date BETWEEN ? AND ? ORDER BY x.session_date, x.start_time, x.sn", studentSn, from, to)));
        m.put("attendance", att);
        // 데일리 테스트 (영역별)
        Map<String, Object> byArea = new LinkedHashMap<>();
        for (Map<String, Object> r : jdbc.queryForList("SELECT COALESCE(area_code, 'OTHER') AS area, COUNT(*) AS cnt, SUM(score) AS score, SUM(max_score) AS max FROM lms_daily_test_result WHERE student_sn = ? AND taken_at BETWEEN ? AND ? GROUP BY COALESCE(area_code, 'OTHER') ORDER BY area", studentSn, from, to)) {
            Map<String, Object> a = new LinkedHashMap<>();
            a.put("label", LmsRows.areaLabel(String.valueOf(r.get("area"))));
            a.put("count", ((Number) r.get("cnt")).intValue());
            a.put("score", r.get("score"));
            a.put("max", r.get("max"));
            a.put("pct", pct(((Number) r.get("score")).doubleValue(), ((Number) r.get("max")).doubleValue()));
            byArea.put(String.valueOf(r.get("area")), a);
        }
        List<Map<String, Object>> tests = LmsRows.normalize(jdbc.queryForList("SELECT test_name AS testName, area_code AS areaCode, score, max_score AS maxScore, taken_at AS takenAt FROM lms_daily_test_result WHERE student_sn = ? AND taken_at BETWEEN ? AND ? ORDER BY taken_at, sn", studentSn, from, to));
        Map<String, Object> ach = new LinkedHashMap<>();
        ach.put("byArea", byArea);
        ach.put("tests", tests);
        double ts = tests.stream().mapToDouble(t -> ((Number) t.get("score")).doubleValue()).sum();
        double tm = tests.stream().mapToDouble(t -> ((Number) t.get("maxScore")).doubleValue()).sum();
        ach.put("overallPct", tm == 0 ? null : pct(ts, tm));
        // 여러 반·강좌를 수강했을 때도 성적 흐름을 한 번에 보여 준다. 리포트 기간과 무관하게 최근 60개 평가를 스냅샷으로 남긴다.
        ach.put("trend", LmsRows.normalize(jdbc.queryForList("SELECT r.taken_at AS takenAt, c.name AS className, r.test_name AS testName, r.area_code AS areaCode, r.score, r.max_score AS maxScore FROM lms_daily_test_result r LEFT JOIN lms_class_session x ON x.sn = r.session_sn LEFT JOIN lms_class c ON c.sn = x.class_sn WHERE r.student_sn = ? ORDER BY r.taken_at, r.sn LIMIT 60", studentSn)));
        ach.put("courseTrend", LmsRows.normalize(jdbc.queryForList("SELECT COALESCE(c.name, '기타 학습') AS className, COUNT(*) AS count, SUM(r.score) AS score, SUM(r.max_score) AS maxScore FROM lms_daily_test_result r LEFT JOIN lms_class_session x ON x.sn = r.session_sn LEFT JOIN lms_class c ON c.sn = x.class_sn WHERE r.student_sn = ? GROUP BY COALESCE(c.name, '기타 학습') ORDER BY MAX(r.taken_at)", studentSn)));
        m.put("achievement", ach);
        // 숙제
        Map<String, Object> hw = new LinkedHashMap<>();
        Map<String, Object> hrow = jdbc.queryForMap("SELECT COUNT(*) AS assigned, SUM(CASE WHEN status <> 'ASSIGNED' THEN 1 ELSE 0 END) AS submitted, "
                + "SUM(CASE WHEN status = 'ASSIGNED' AND due_at IS NOT NULL AND due_at < NOW() THEN 1 ELSE 0 END) AS overdue, SUM(score) AS score, SUM(CASE WHEN score IS NOT NULL THEN max_score ELSE 0 END) AS max "
                + "FROM lms_homework_assignment WHERE student_sn = ? AND assigned_at BETWEEN ? AND ?", studentSn, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        int assigned = ((Number) hrow.get("assigned")).intValue();
        int submitted = hrow.get("submitted") == null ? 0 : ((Number) hrow.get("submitted")).intValue();
        hw.put("assigned", assigned);
        hw.put("submitted", submitted);
        hw.put("overdue", hrow.get("overdue") == null ? 0 : ((Number) hrow.get("overdue")).intValue());
        hw.put("submitRate", assigned == 0 ? null : pct(submitted, assigned));
        double hs = hrow.get("score") == null ? 0 : ((Number) hrow.get("score")).doubleValue();
        double hm = hrow.get("max") == null ? 0 : ((Number) hrow.get("max")).doubleValue();
        hw.put("scorePct", hm == 0 ? null : pct(hs, hm));
        hw.put("items", LmsRows.normalize(jdbc.queryForList("SELECT h.title, h.area_code AS areaCode, a.status, a.assigned_at AS assignedAt, a.due_at AS dueAt, a.submitted_at AS submittedAt, a.score, a.max_score AS maxScore FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn WHERE a.student_sn = ? AND a.assigned_at BETWEEN ? AND ? ORDER BY a.assigned_at, a.sn", studentSn, from.atStartOfDay(), to.plusDays(1).atStartOfDay())));
        m.put("homework", hw);
        // 오답 (숙제 답안 JSON 에서 영역별 오답 수)
        Map<String, int[]> wrongByArea = new LinkedHashMap<>();
        for (Map<String, Object> r : jdbc.queryForList("SELECT h.area_code AS area, a.answers FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn WHERE a.student_sn = ? AND a.answers IS NOT NULL AND a.assigned_at BETWEEN ? AND ?", studentSn, from.atStartOfDay(), to.plusDays(1).atStartOfDay())) {
            String area = r.get("area") == null ? "OTHER" : String.valueOf(r.get("area"));
            int[] acc = wrongByArea.computeIfAbsent(area, k -> new int[2]);
            try {
                for (Map<String, Object> x : json.readValue(String.valueOf(r.get("answers")), new TypeReference<List<Map<String, Object>>>() {
                })) {
                    if (x.get("correct") != null) {
                        acc[1]++;
                        if (Boolean.FALSE.equals(x.get("correct"))) {
                            acc[0]++;
                        }
                    }
                }
            } catch (Exception e) {
                // ignore malformed
            }
        }
        List<Map<String, Object>> mistakes = new ArrayList<>();
        wrongByArea.forEach((k, v) -> {
            Map<String, Object> x = new LinkedHashMap<>();
            x.put("area", k);
            x.put("label", LmsRows.areaLabel(k));
            x.put("wrong", v[0]);
            x.put("graded", v[1]);
            x.put("wrongPct", v[1] == 0 ? null : pct(v[0], v[1]));
            mistakes.add(x);
        });
        mistakes.sort((a, b) -> Integer.compare((Integer) b.get("wrong"), (Integer) a.get("wrong")));
        m.put("mistakes", mistakes);
        // 문항별 정오답은 보호자가 "무엇을" 복습해야 하는지 알 수 있는 원본이다. 정답·제출답·문제 문구를 함께 보존한다.
        List<Map<String, Object>> questionResults = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("SELECT h.title, h.area_code AS area, h.content, a.answers FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn WHERE a.student_sn = ? AND a.answers IS NOT NULL AND a.assigned_at BETWEEN ? AND ? ORDER BY a.assigned_at, a.sn", studentSn, from.atStartOfDay(), to.plusDays(1).atStartOfDay())) {
            try {
                Map<Integer, Map<String, Object>> items = new LinkedHashMap<>();
                Map<String, Object> content = json.readValue(String.valueOf(r.get("content")), MAP);
                Object rawItems = content.get("items");
                if (rawItems instanceof List<?> list) {
                    for (Object raw : list) {
                        if (raw instanceof Map<?, ?> item && item.get("no") instanceof Number no) {
                            @SuppressWarnings("unchecked") Map<String, Object> typed = (Map<String, Object>) item;
                            items.put(no.intValue(), typed);
                        }
                    }
                }
                for (Map<String, Object> answer : json.readValue(String.valueOf(r.get("answers")), new TypeReference<List<Map<String, Object>>>() {})) {
                    int no = answer.get("no") instanceof Number n ? n.intValue() : 0;
                    Map<String, Object> item = items.getOrDefault(no, Map.of());
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("homeworkTitle", r.get("title")); out.put("areaCode", r.get("area")); out.put("no", no);
                    out.put("question", item.get("question")); out.put("answer", answer.get("answer")); out.put("correctAnswer", item.get("answer")); out.put("correct", answer.get("correct"));
                    questionResults.add(out);
                }
            } catch (Exception ignored) { /* malformed legacy content does not block a report */ }
        }
        m.put("questionResults", questionResults);
        // 다음 과제: 미제출 숙제 + 다가오는 수업
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("pendingHomework", LmsRows.normalize(jdbc.queryForList("SELECT h.title, a.due_at AS dueAt FROM lms_homework_assignment a JOIN lms_homework h ON h.sn = a.homework_sn WHERE a.student_sn = ? AND a.status = 'ASSIGNED' ORDER BY a.due_at IS NULL, a.due_at LIMIT 5", studentSn)));
        next.put("upcomingSessions", LmsRows.normalize(jdbc.queryForList("SELECT x.session_date AS sessionDate, TIME_FORMAT(x.start_time, '%H:%i') AS startTime, TIME_FORMAT(x.end_time, '%H:%i') AS endTime, x.topic, x.homework_plan AS homeworkPlan FROM lms_class_session x JOIN lms_student s ON s.class_sn = x.class_sn WHERE s.sn = ? AND x.session_date > ? AND x.status = 'PLANNED' ORDER BY x.session_date, x.start_time LIMIT 4", studentSn, to)));
        m.put("nextTasks", next);
        // 레벨·반 (참고)
        Map<String, Object> st = jdbc.queryForMap("SELECT s.userid, s.level_code AS levelCode, c.name AS className, c.weekdays, TIME_FORMAT(c.start_time, '%H:%i') AS startTime, TIME_FORMAT(c.end_time, '%H:%i') AS endTime, w.name AS teacherName FROM lms_student s LEFT JOIN lms_class c ON c.sn = s.class_sn LEFT JOIN wiz_admin w ON w.id = c.teacher_userid WHERE s.sn = ?", studentSn);
        m.put("student", st);
        // 구매 이력은 수강생 앱 마이페이지와 동일한 원본을 사용한다. 기간에 묶지 않아 보호자가 이용 중인 상품과 전체 결제 이력을 함께 확인할 수 있다.
        String userid = st.get("userid") == null ? "" : String.valueOf(st.get("userid"));
        List<Map<String, Object>> purchases = new ArrayList<>();
        purchases.addAll(LmsRows.normalize(jdbc.queryForList("SELECT '강좌' AS type, a.attcode AS orderId, a.lecname AS name, COALESCE(a.total_price, a.lec_price, 0) AS price, DATE_FORMAT(COALESCE(a.pay_date, a.order_date), '%Y-%m-%d') AS date, a.status FROM wiz_lecatt a WHERE a.memid = ?", userid)));
        purchases.addAll(LmsRows.normalize(jdbc.queryForList("SELECT '시험' AS type, CAST(t.orderid AS CHAR) AS orderId, t.testname AS name, COALESCE(t.total_price, t.test_price, 0) AS price, LEFT(COALESCE(t.pay_date, t.order_date), 10) AS date, t.status FROM wiz_test_order t WHERE t.memid = ?", userid)));
        purchases.addAll(LmsRows.normalize(jdbc.queryForList("SELECT '교재' AS type, b.orderid AS orderId, b.prdname AS name, COALESCE(b.prdprice, 0) * COALESCE(b.amount, 1) AS price, DATE_FORMAT(b.wdate, '%Y-%m-%d') AS date, b.status FROM wiz_basket b WHERE b.opttitle7 = ? AND b.prdtype = 'P' AND b.userdel = 'N'", userid)));
        purchases.sort((a, b) -> String.valueOf(b.getOrDefault("date", "")).compareTo(String.valueOf(a.getOrDefault("date", ""))));
        double purchaseTotal = purchases.stream().mapToDouble(p -> p.get("price") instanceof Number n ? n.doubleValue() : 0).sum();
        m.put("purchases", Map.of("count", purchases.size(), "totalAmount", purchaseTotal, "items", purchases));
        return m;
    }

    private static BigDecimal pct(double a, double b) {
        return b == 0 ? null : BigDecimal.valueOf(a * 100.0 / b).setScale(1, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------ 생성

    @Transactional
    public Map<String, Object> generate(long studentSn, LocalDate from, LocalDate to, String actor) {
        if (to.isBefore(from) || to.isAfter(from.plusMonths(3))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "기간은 시작일 이후 3개월 이내여야 합니다.");
        }
        if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_student WHERE sn = ?", Integer.class, studentSn) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다: " + studentSn);
        }
        Map<String, Object> metrics = buildMetrics(studentSn, from, to);
        Long templateSn = rules.active(TEMPLATE_CODE).map(r -> ((Number) r.get("sn")).longValue()).orElse(null);
        String token = UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO lms_report (student_sn, period_from, period_to, template_sn, metrics, status, view_token, view_expires) VALUES (?, ?, ?, ?, ?, 'DRAFT', ?, NOW() + INTERVAL ? DAY)",
                studentSn, from, to, templateSn, json.writeValueAsString(metrics), token, viewDays);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("studentId", studentSn);
        input.put("period", from + " ~ " + to);
        input.put("attendance", metrics.get("attendance"));
        input.put("achievement", ((Map<?, ?>) metrics.get("achievement")).get("byArea"));
        input.put("homework", metrics.get("homework"));
        input.put("mistakes", metrics.get("mistakes"));
        input.put("nextTasks", metrics.get("nextTasks"));
        long jobSn = aiJobs.enqueue(AiJobType.REPORT, studentSn, "lms_report", sn, input, actor);
        jdbc.update("UPDATE lms_report SET ai_job_sn = ? WHERE sn = ?", jobSn, sn);
        log.info("report {} generated for student {} ({}..{}) by {}", sn, studentSn, from, to, actor);
        return detail(sn);
    }

    @Transactional
    public List<Long> generateForClass(long classSn, LocalDate from, LocalDate to, String actor) {
        List<Long> out = new ArrayList<>();
        for (Long s : jdbc.queryForList("SELECT student_sn FROM lms_class_student WHERE class_sn = ? AND left_at IS NULL", Long.class, classSn)) {
            out.add(((Number) generate(s, from, to, actor).get("sn")).longValue());
        }
        if (out.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "반에 학생이 없습니다.");
        }
        return out;
    }

    // ------------------------------------------------------------------ 조회

    /** @param teacher 강사 userid 면 담당 반 학생의 리포트만, null 이면 전체 */
    public Map<String, Object> list(String status, String q, Long studentSn, int page, int size, String teacher) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacher != null) {
            where.append(" AND ").append(TeacherScope.STUDENT);
            args.add(teacher);
        }
        if (status != null && !status.isBlank()) {
            where.append(" AND r.status = ?");
            args.add(status.toUpperCase());
        }
        if (studentSn != null) {
            where.append(" AND r.student_sn = ?");
            args.add(studentSn);
        }
        if (q != null && !q.isBlank()) {
            where.append(" AND s.name LIKE ?");
            args.add("%" + q.strip() + "%");
        }
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(1, page);
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + FROM + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + COLUMNS + FROM + where + " ORDER BY r.created_at DESC, r.sn DESC LIMIT ? OFFSET ?", args.toArray());
        items.forEach(this::decorate);
        items.forEach(r -> r.remove("metrics"));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    /** @param teacher 강사 userid 면 담당 반 학생의 리포트만 집계, null 이면 전체 */
    public Map<String, Object> stats(String teacher) {
        String scope = teacher == null ? "1=1" : String.format(TeacherScope.STUDENT_SN_IN, "r.student_sn");
        Object[] args = teacher == null ? new Object[0] : new Object[] { teacher };
        Map<String, Object> by = new LinkedHashMap<>();
        for (String s : List.of("DRAFT", "APPROVED", "SENT", "FAILED")) {
            by.put(s, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT r.status, COUNT(*) AS cnt FROM lms_report r WHERE " + scope + " GROUP BY r.status", args)) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("byStatus", by);
        out.put("awaitingDraft", jdbc.queryForObject("SELECT COUNT(*) FROM lms_report r WHERE r.status = 'DRAFT' AND (r.draft_text IS NULL OR r.draft_text = '') AND " + scope, Integer.class, args));
        out.put("viewed", jdbc.queryForObject("SELECT COUNT(*) FROM lms_report r WHERE r.status = 'SENT' AND r.viewed_at IS NOT NULL AND " + scope, Integer.class, args));
        out.put("schedules", jdbc.queryForObject("SELECT COUNT(*) FROM lms_report_schedule r WHERE r.active = 'Y' AND " + scope, Integer.class, args));
        out.put("provider", notifications.provider());
        return out;
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLUMNS + FROM + " WHERE r.sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(decorate(rows.get(0)));
    }

    public Map<String, Object> detail(long sn) {
        Map<String, Object> r = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "리포트가 없습니다."));
        r.put("notifications", notifications.forReport(sn));
        return r;
    }

    private Map<String, Object> decorate(Map<String, Object> row) {
        LmsRows.normalize(row);
        Object m = row.remove("metricsJson");
        try {
            row.put("metrics", m == null ? null : json.readValue(String.valueOf(m), MAP));
        } catch (Exception e) {
            row.put("metrics", null);
        }
        row.put("viewUrl", viewUrl(String.valueOf(row.get("viewToken"))));
        row.put("pdfUrl", pdfUrl(String.valueOf(row.get("viewToken"))));
        try {
            row.put("monthly", isMonthly(LocalDate.parse(String.valueOf(row.get("periodFrom")).substring(0, 10)), LocalDate.parse(String.valueOf(row.get("periodTo")).substring(0, 10))));
        } catch (RuntimeException e) {
            row.put("monthly", false);
        }
        return row;
    }

    // ------------------------------------------------------------------ 승인·발송

    @Transactional
    public Map<String, Object> saveText(long sn, String finalText, String actor) {
        Map<String, Object> r = detail(sn);
        if ("SENT".equals(r.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "발송된 리포트는 수정할 수 없습니다.");
        }
        if (finalText == null || finalText.isBlank() || finalText.length() > 6000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "본문은 1~6000자여야 합니다.");
        }
        jdbc.update("UPDATE lms_report SET final_text = ? WHERE sn = ?", finalText.strip(), sn);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> approve(long sn, String finalText, String actor) {
        Map<String, Object> r = detail(sn);
        if (!"DRAFT".equals(r.get("status")) && !"FAILED".equals(r.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, r.get("status") + " 상태는 승인할 수 없습니다.");
        }
        String text = finalText != null && !finalText.isBlank() ? finalText.strip() : r.get("finalText") != null ? (String) r.get("finalText") : (String) r.get("draftText");
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "본문이 비어 있습니다. AI 초안이 아직 없으면 잠시 후 다시 시도하거나 직접 작성하세요.");
        }
        jdbc.update("UPDATE lms_report SET final_text = ?, status = 'APPROVED', approved_by = ?, approved_at = NOW() WHERE sn = ?", text, actor, sn);
        log.info("report {} approved by {}", sn, actor);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> send(long sn, String actor) {
        Map<String, Object> r = detail(sn);
        if (!"APPROVED".equals(r.get("status")) && !"FAILED".equals(r.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인(APPROVED)된 리포트만 발송할 수 있습니다.");
        }
        if ("N".equals(r.get("alimtalkOptin"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "보호자가 알림톡 수신을 거부했습니다. 다른 방법으로 안내하세요.");
        }
        String phone = (String) r.get("guardianPhone");
        if (phone == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "보호자 연락처가 없습니다.");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("studentName", r.get("studentName"));
        payload.put("period", r.get("periodFrom") + " ~ " + r.get("periodTo"));
        payload.put("url", r.get("viewUrl"));
        payload.put("pdfUrl", pdfUrl(String.valueOf(r.get("viewToken"))));
        try {
            notifications.send(((Number) r.get("studentSn")).longValue(), sn, phone, "PARENT_REPORT_LINK", payload);
            jdbc.update("UPDATE lms_report SET status = 'SENT', view_expires = GREATEST(COALESCE(view_expires, NOW()), NOW() + INTERVAL ? DAY) WHERE sn = ?", viewDays, sn);
        } catch (ResponseStatusException e) {
            jdbc.update("UPDATE lms_report SET status = 'FAILED' WHERE sn = ?", sn);
            throw e;
        }
        log.info("report {} sent by {} via {}", sn, actor, notifications.provider());
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> regenerateText(long sn, String actor) {
        Map<String, Object> r = detail(sn);
        if ("SENT".equals(r.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "발송된 리포트입니다.");
        }
        Map<String, Object> metrics = (Map<String, Object>) r.get("metrics");
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("studentId", r.get("studentSn"));
        input.put("period", r.get("periodFrom") + " ~ " + r.get("periodTo"));
        input.put("attendance", metrics.get("attendance"));
        input.put("achievement", ((Map<?, ?>) metrics.get("achievement")).get("byArea"));
        input.put("homework", metrics.get("homework"));
        input.put("mistakes", metrics.get("mistakes"));
        input.put("nextTasks", metrics.get("nextTasks"));
        long jobSn = aiJobs.enqueue(AiJobType.REPORT, ((Number) r.get("studentSn")).longValue(), "lms_report", sn, input, actor);
        jdbc.update("UPDATE lms_report SET ai_job_sn = ? WHERE sn = ?", jobSn, sn);
        return detail(sn);
    }

    // ------------------------------------------------------------------ 일정 (주 2회 자동 생성)

    public List<Map<String, Object>> schedules() {
        return LmsRows.normalize(jdbc.queryForList("SELECT sc.sn, sc.student_sn AS studentSn, s.name AS studentName, c.name AS className, sc.weekdays, sc.run_time AS runTime, sc.active, sc.next_run_at AS nextRunAt, sc.updated_at AS updatedAt "
                + "FROM lms_report_schedule sc JOIN lms_student s ON s.sn = sc.student_sn LEFT JOIN lms_class c ON c.sn = s.class_sn ORDER BY sc.active DESC, s.name"));
    }

    @Transactional
    public Map<String, Object> upsertSchedule(long studentSn, String weekdays, String runTime, boolean active) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_student WHERE sn = ?", Integer.class, studentSn) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다.");
        }
        String wd = com.kh.lms.classroom.ClassService.normalizeWeekdays(weekdays == null || weekdays.isBlank() ? "WED,SAT" : weekdays);
        if (wd.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "요일이 필요합니다.");
        }
        LocalTime t;
        try {
            t = LocalTime.parse(runTime == null || runTime.isBlank() ? "18:00" : runTime.strip().length() == 5 ? runTime.strip() + ":00" : runTime.strip());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "시각은 HH:mm 형식이어야 합니다.");
        }
        LocalDateTime next = nextRun(wd, t, LocalDateTime.now());
        jdbc.update("INSERT INTO lms_report_schedule (student_sn, weekdays, run_time, active, next_run_at) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE weekdays = VALUES(weekdays), run_time = VALUES(run_time), active = VALUES(active), next_run_at = VALUES(next_run_at)",
                studentSn, wd, t, active ? "Y" : "N", next);
        return schedules().stream().filter(s -> ((Number) s.get("studentSn")).longValue() == studentSn).findFirst().orElseThrow();
    }

    static LocalDateTime nextRun(String weekdays, LocalTime time, LocalDateTime after) {
        List<DayOfWeek> days = new ArrayList<>();
        for (String d : weekdays.split(",")) {
            switch (d.trim()) {
                case "MON" -> days.add(DayOfWeek.MONDAY);
                case "TUE" -> days.add(DayOfWeek.TUESDAY);
                case "WED" -> days.add(DayOfWeek.WEDNESDAY);
                case "THU" -> days.add(DayOfWeek.THURSDAY);
                case "FRI" -> days.add(DayOfWeek.FRIDAY);
                case "SAT" -> days.add(DayOfWeek.SATURDAY);
                case "SUN" -> days.add(DayOfWeek.SUNDAY);
                default -> {
                }
            }
        }
        for (int i = 0; i <= 7; i++) {
            LocalDateTime cand = after.toLocalDate().plusDays(i).atTime(time);
            if (days.contains(cand.getDayOfWeek()) && cand.isAfter(after)) {
                return cand;
            }
        }
        return after.plusDays(7);
    }

    /** 워커: 기한이 된 일정으로 최근 7일 리포트 생성. @return 생성 수 */
    public int runDueSchedules() {
        List<Map<String, Object>> due = jdbc.queryForList("SELECT sn, student_sn, weekdays, run_time FROM lms_report_schedule WHERE active = 'Y' AND next_run_at <= NOW() LIMIT 20");
        int n = 0;
        for (Map<String, Object> s : due) {
            long studentSn = ((Number) s.get("student_sn")).longValue();
            try {
                LocalDate to = LocalDate.now();
                generate(studentSn, to.minusDays(6), to, "SCHEDULE");
                n++;
            } catch (RuntimeException e) {
                log.warn("scheduled report for student {} failed: {}", studentSn, e.getMessage());
            }
            LocalTime t = s.get("run_time") instanceof java.sql.Time tm ? tm.toLocalTime() : LocalTime.of(18, 0);
            jdbc.update("UPDATE lms_report_schedule SET next_run_at = ? WHERE sn = ?", nextRun(String.valueOf(s.get("weekdays")), t, LocalDateTime.now()), s.get("sn"));
        }
        return n;
    }

    // ------------------------------------------------------------------ AI 결과 (핸들러에서 호출하지 않음: 순환 방지, ReportResultHandler 가 직접 UPDATE)
}
