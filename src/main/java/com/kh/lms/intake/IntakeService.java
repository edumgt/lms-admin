package com.kh.lms.intake;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * 접수 관리 (lms_intake / lms_intake_log). 접수 자체는 lms-student 공개 폼이 만들고, 이 서비스는 조회·상태 전이·학생 전환을 맡는다.
 * 상태 전이: RECEIVED → CONTACTED → RESERVED → DONE, 종료 전 어느 상태에서든 CANCELLED. 전이마다 lms_intake_log 에 남긴다.
 */
@Service
public class IntakeService {

    public static final List<String> STATUSES = List.of("RECEIVED", "CONTACTED", "RESERVED", "DONE", "CANCELLED");
    public static final List<String> KINDS = List.of("CONSULT", "LEVEL_TEST");
    private static final String COLUMNS = "sn, kind, student_name AS studentName, student_school AS studentSchool, student_grade AS studentGrade, "
            + "guardian_name AS guardianName, guardian_phone AS guardianPhone, preferred_at AS preferredAt, preferred_at2 AS preferredAt2, "
            + "message, source, status, reserved_at AS reservedAt, assigned_to AS assignedTo, student_sn AS studentSn, "
            + "(SELECT m.id FROM lms_student s JOIN wiz_member m ON m.id = s.userid WHERE s.sn = lms_intake.student_sn) AS onlineId, "
            + "privacy_consent AS privacyConsent, created_at AS createdAt, updated_at AS updatedAt";

    private final JdbcTemplate jdbc;
    private final String studentBaseUrl;

    public IntakeService(JdbcTemplate jdbc, @org.springframework.beans.factory.annotation.Value("${app.student.base-url:http://localhost:8081}") String studentBaseUrl) {
        this.jdbc = jdbc;
        this.studentBaseUrl = studentBaseUrl.replaceAll("/+$", "");
    }

    public Map<String, Object> list(String status, String kind, String q, String from, String to, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (notBlank(status)) {
            where.append(" AND status = ?");
            args.add(status.toUpperCase());
        }
        if (notBlank(kind)) {
            where.append(" AND kind = ?");
            args.add(kind.toUpperCase());
        }
        if (notBlank(q)) {
            where.append(" AND (student_name LIKE ? OR guardian_phone LIKE ? OR guardian_name LIKE ?)");
            String like = "%" + q.strip() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (notBlank(from)) {
            where.append(" AND created_at >= ?");
            args.add(parseDate(from, "from").atStartOfDay());
        }
        if (notBlank(to)) {
            where.append(" AND created_at < ?");
            args.add(parseDate(to, "to").plusDays(1).atStartOfDay());
        }
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(1, page);
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM lms_intake" + where, Integer.class, args.toArray());
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(safeSize);
        pageArgs.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + COLUMNS + " FROM lms_intake" + where
                + " ORDER BY created_at DESC, sn DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        items.forEach(IntakeService::normalize);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    /** 상태별 건수 + 오늘 접수 수 + 처리 대기(RECEIVED) 중 24시간 지난 건수. */
    public Map<String, Object> stats() {
        Map<String, Object> byStatus = new LinkedHashMap<>();
        for (String s : STATUSES) {
            byStatus.put(s, 0);
        }
        for (Map<String, Object> row : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_intake GROUP BY status")) {
            byStatus.put(String.valueOf(row.get("status")), ((Number) row.get("cnt")).intValue());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("byStatus", byStatus);
        out.put("total", byStatus.values().stream().mapToInt(v -> (Integer) v).sum());
        out.put("today", jdbc.queryForObject("SELECT COUNT(*) FROM lms_intake WHERE created_at >= CURDATE()", Integer.class));
        out.put("overdue", jdbc.queryForObject(
                "SELECT COUNT(*) FROM lms_intake WHERE status = 'RECEIVED' AND created_at < NOW() - INTERVAL 1 DAY", Integer.class));
        return out;
    }

    /** Confirmed consultation dates shown alongside the legacy general calendar. End date is exclusive. */
    public List<Map<String, Object>> consultationCalendar(String from, String to) {
        LocalDate start = parseDate(from, "from");
        LocalDate end = parseDate(to, "to");
        if (!end.isAfter(start) || end.isAfter(start.plusYears(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 기간은 1년 이내여야 합니다.");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT sn, student_sn AS studentSn, student_name AS studentName, "
                        + "guardian_name AS guardianName, reserved_at AS reservedAt, status, assigned_to AS assignedTo, "
                        + "CASE WHEN message LIKE '[DEMO-CONSULT-20261112-%' THEN 1 ELSE 0 END AS demo "
                        + "FROM lms_intake WHERE kind = 'CONSULT' AND status <> 'CANCELLED' "
                        + "AND reserved_at >= ? AND reserved_at < ? ORDER BY reserved_at, sn",
                Timestamp.valueOf(start.atStartOfDay()), Timestamp.valueOf(end.atStartOfDay()));
        rows.forEach(IntakeService::normalize);
        return rows;
    }

    /** Compact GNB counters; consultation reservations and unhandled requests share the intake source of truth. */
    public Map<String, Object> consultationAlerts() {
        return jdbc.queryForMap("SELECT "
                + "COUNT(CASE WHEN status = 'RESERVED' AND reserved_at >= CURDATE() AND reserved_at < CURDATE() + INTERVAL 1 DAY THEN 1 END) AS today, "
                + "COUNT(CASE WHEN status = 'RESERVED' AND reserved_at >= CURDATE() + INTERVAL 1 DAY AND reserved_at < CURDATE() + INTERVAL 8 DAY THEN 1 END) AS upcoming, "
                + "COUNT(CASE WHEN status = 'RESERVED' AND reserved_at < NOW() THEN 1 END) AS overdue, "
                + "COUNT(CASE WHEN status IN ('RECEIVED', 'CONTACTED') THEN 1 END) AS pending "
                + "FROM lms_intake WHERE kind = 'CONSULT'");
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLUMNS + " FROM lms_intake WHERE sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(normalize(rows.get(0)));
    }

    public Map<String, Object> detail(long sn) {
        Map<String, Object> intake = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(intake);
        List<Map<String, Object>> logs = jdbc.queryForList("SELECT sn, from_status AS fromStatus, to_status AS toStatus, note, actor, created_at AS createdAt "
                + "FROM lms_intake_log WHERE intake_sn = ? ORDER BY created_at, sn", sn);
        logs.forEach(IntakeService::normalize);
        out.put("logs", logs);
        Object studentSn = intake.get("studentSn");
        if (studentSn != null) {
            List<Map<String, Object>> st = jdbc.queryForList("SELECT s.sn, s.name, s.school, s.grade, s.status, s.level_code AS levelCode, m.id AS onlineId, "
                    + "g.name AS guardianName, g.phone AS guardianPhone FROM lms_student s LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn "
                    + "LEFT JOIN wiz_member m ON m.id = s.userid WHERE s.sn = ?",
                    ((Number) studentSn).longValue());
            out.put("student", st.isEmpty() ? null : st.get(0));
        }
        out.put("nextStatus", nextOf(String.valueOf(intake.get("status"))));
        if (studentSn != null) {
            List<Map<String, Object>> attempts = jdbc.queryForList("SELECT a.sn, a.status, a.access_token AS accessToken, a.token_expires AS tokenExpires, a.started_at AS startedAt, "
                    + "a.submitted_at AS submittedAt, a.total_score AS totalScore, a.max_score AS maxScore, a.scored_at AS scoredAt, a.created_at AS createdAt, t.title AS testTitle, "
                    + "(SELECT d.sn FROM lms_diagnosis d WHERE d.attempt_sn = a.sn ORDER BY d.sn DESC LIMIT 1) AS diagnosisSn "
                    + "FROM lms_test_attempt a JOIN lms_level_test t ON t.sn = a.test_sn WHERE a.student_sn = ? ORDER BY a.sn DESC", ((Number) studentSn).longValue());
            attempts.forEach(IntakeService::normalize);
            attempts.forEach(a -> a.put("url", studentBaseUrl + "/level-test/" + a.get("accessToken")));
            out.put("attempts", attempts);
        }
        return out;
    }

    /** 체인상의 다음 상태. 종료 상태면 null. */
    static String nextOf(String status) {
        return switch (status) {
            case "RECEIVED" -> "CONTACTED";
            case "CONTACTED" -> "RESERVED";
            case "RESERVED" -> "DONE";
            default -> null;
        };
    }

    @Transactional
    public Map<String, Object> changeStatus(long sn, String rawStatus, String note, String reservedAt, String assignedTo, String actor) {
        Map<String, Object> intake = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        String current = String.valueOf(intake.get("status"));
        String target = rawStatus == null ? "" : rawStatus.strip().toUpperCase();
        if (!STATUSES.contains(target)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 " + STATUSES + " 중 하나여야 합니다.");
        }
        boolean terminal = current.equals("DONE") || current.equals("CANCELLED");
        boolean allowed = target.equals("CANCELLED") ? !terminal : target.equals(nextOf(current));
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, current + " 상태에서는 " + target + " 로 바꿀 수 없습니다.");
        }
        LocalDateTime reserved = parseDateTime(reservedAt, "reservedAt");
        if (target.equals("RESERVED") && reserved == null && intake.get("reservedAt") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "예약 확정에는 예약 일시(reservedAt)가 필요합니다.");
        }
        String assignee = notBlank(assignedTo) ? assignedTo.strip() : null;
        if (assignee != null) {
            requireStaff(assignee);
        }
        jdbc.update("UPDATE lms_intake SET status = ?, reserved_at = COALESCE(?, reserved_at), assigned_to = COALESCE(?, assigned_to) WHERE sn = ?",
                target, reserved == null ? null : Timestamp.valueOf(reserved), assignee, sn);
        log(sn, current, target, note, actor);
        return detail(sn);
    }

    /** 담당자만 바꾼다 (상태 유지). 이력에는 note 로 남긴다. */
    @Transactional
    public Map<String, Object> assign(long sn, String assignedTo, String actor) {
        Map<String, Object> intake = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        String assignee = notBlank(assignedTo) ? assignedTo.strip() : null;
        if (assignee != null) {
            requireStaff(assignee);
        }
        jdbc.update("UPDATE lms_intake SET assigned_to = ? WHERE sn = ?", assignee, sn);
        String status = String.valueOf(intake.get("status"));
        log(sn, status, status, assignee == null ? "담당 해제" : "담당 배정: " + assignee, actor);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> update(long sn, Map<String, Object> body, String actor) {
        Map<String, Object> intake = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        String school = text(body.get("studentSchool"), "학교", 50);
        String grade = text(body.get("studentGrade"), "학년", 10);
        String guardianName = text(body.get("guardianName"), "보호자 이름", 50);
        String message = text(body.get("message"), "메모", 1000);
        LocalDateTime p1 = parseDateTime(str(body.get("preferredAt")), "preferredAt");
        LocalDateTime p2 = parseDateTime(str(body.get("preferredAt2")), "preferredAt2");
        jdbc.update("UPDATE lms_intake SET student_school = ?, student_grade = ?, guardian_name = ?, message = ?, preferred_at = ?, preferred_at2 = ? WHERE sn = ?",
                school, grade, guardianName, message, p1 == null ? null : Timestamp.valueOf(p1), p2 == null ? null : Timestamp.valueOf(p2), sn);
        String status = String.valueOf(intake.get("status"));
        log(sn, status, status, "접수 내용 수정", actor);
        return detail(sn);
    }

    /**
     * 전화·방문 접수를 운영자가 직접 등록한다 (공개 폼을 거치지 않는 접수). 이미 통화·대면한 건이므로 CONTACTED 로 시작하고 등록자가 담당자가 된다.
     * 학생 전환은 기존 흐름(convert) 그대로.
     */
    @Transactional
    public Map<String, Object> createByStaff(Map<String, Object> body, String actor) {
        String kind = body.get("kind") == null ? "CONSULT" : String.valueOf(body.get("kind")).toUpperCase();
        if (!KINDS.contains(kind)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "kind 는 " + KINDS + " 중 하나여야 합니다.");
        }
        String source = body.get("source") == null ? "PHONE" : String.valueOf(body.get("source")).toUpperCase();
        if (!List.of("PHONE", "VISIT").contains(source)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "source 는 PHONE 또는 VISIT 입니다.");
        }
        String name = text(body.get("studentName"), "학생 이름", 50);
        if (name == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "학생 이름은 필수입니다.");
        }
        String phone = str(body.get("guardianPhone")) == null ? "" : str(body.get("guardianPhone")).replaceAll("[^0-9]", "");
        if (!phone.matches("\\d{9,11}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "보호자 연락처는 숫자 9~11자리여야 합니다.");
        }
        LocalDateTime preferred = parseDateTime(str(body.get("preferredAt")), "preferredAt");
        jdbc.update("INSERT INTO lms_intake (kind, student_name, student_school, student_grade, guardian_name, guardian_phone, preferred_at, message, source, status, assigned_to, privacy_consent) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'CONTACTED', ?, ?)",
                kind, name, text(body.get("studentSchool"), "학교", 50), text(body.get("studentGrade"), "학년", 10), text(body.get("guardianName"), "보호자 이름", 50), phone,
                preferred == null ? null : Timestamp.valueOf(preferred), text(body.get("message"), "메모", 1000), source, actor,
                Boolean.FALSE.equals(body.get("privacyConsent")) ? "N" : "Y");
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        log(sn, null, "CONTACTED", "운영자 직접 등록 (" + source + ")", actor);
        return detail(sn);
    }

    /**
     * 접수 → 학생 전환. 보호자는 전화번호로 재사용하고, 학생은 접수 종류에 따라 PROSPECT(상담) / TESTED(레벨테스트 예정) 로 만든다.
     * 이미 전환된 건이면 409. 3단계 레벨테스트 링크 발급은 이 student_sn 을 전제로 한다.
     */
    @Transactional
    public Map<String, Object> convert(long sn, String actor) {
        Map<String, Object> intake = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        if (intake.get("studentSn") != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 학생으로 전환된 접수입니다. (student_sn=" + intake.get("studentSn") + ")");
        }
        if ("CANCELLED".equals(intake.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "취소된 접수는 학생으로 전환할 수 없습니다.");
        }
        String phone = String.valueOf(intake.get("guardianPhone"));
        String guardianName = intake.get("guardianName") == null || String.valueOf(intake.get("guardianName")).isBlank()
                ? intake.get("studentName") + " 보호자" : String.valueOf(intake.get("guardianName"));
        List<Long> existing = jdbc.queryForList("SELECT sn FROM lms_guardian WHERE phone = ? ORDER BY sn LIMIT 1", Long.class, phone);
        long guardianSn;
        if (existing.isEmpty()) {
            jdbc.update("INSERT INTO lms_guardian (name, phone, alimtalk_optin) VALUES (?, ?, 'Y')", guardianName, phone);
            guardianSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        } else {
            guardianSn = existing.get(0);
        }
        String studentStatus = "LEVEL_TEST".equals(intake.get("kind")) ? "TESTED" : "PROSPECT";
        jdbc.update("INSERT INTO lms_student (name, school, grade, guardian_sn, status, memo) VALUES (?, ?, ?, ?, ?, ?)",
                intake.get("studentName"), intake.get("studentSchool"), intake.get("studentGrade"), guardianSn, studentStatus,
                "접수 #" + sn + " 에서 전환");
        long studentSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        jdbc.update("UPDATE lms_intake SET student_sn = ? WHERE sn = ?", studentSn, sn);
        String status = String.valueOf(intake.get("status"));
        log(sn, status, status, "학생 전환: student_sn=" + studentSn + (existing.isEmpty() ? ", 보호자 신규" : ", 보호자 재사용 sn=" + guardianSn), actor);
        return detail(sn);
    }

    private void log(long sn, String from, String to, String note, String actor) {
        jdbc.update("INSERT INTO lms_intake_log (intake_sn, from_status, to_status, note, actor) VALUES (?, ?, ?, ?, ?)",
                sn, from, to, text(note, "note", 500), actor);
    }

    private void requireStaff(String userid) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM wiz_admin WHERE id = ?", Integer.class, userid);
        if (n == null || n == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "담당자 계정이 없습니다: " + userid);
        }
    }

    // --- helpers -----------------------------------------------------------

    /** DATETIME → KST 벽시계 문자열 (공통 LmsRows 위임). */
    static Map<String, Object> normalize(Map<String, Object> row) {
        return com.kh.lms.LmsRows.normalize(row);
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static String text(Object o, String label, int max) {
        String s = str(o);
        if (s == null || s.isBlank()) {
            return null;
        }
        s = s.strip();
        if (s.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "은(는) " + max + "자 이내여야 합니다.");
        }
        return s;
    }

    private static LocalDate parseDate(String raw, String label) {
        try {
            return LocalDate.parse(raw.strip());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " 은 YYYY-MM-DD 형식이어야 합니다.");
        }
    }

    static LocalDateTime parseDateTime(String raw, String label) {
        if (!notBlank(raw)) {
            return null;
        }
        String t = raw.strip().replace(' ', 'T');
        try {
            return LocalDateTime.parse(t.length() == 16 ? t + ":00" : t);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " 형식이 올바르지 않습니다. (YYYY-MM-DDTHH:mm)");
        }
    }
}
