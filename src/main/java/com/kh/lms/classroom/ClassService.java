package com.kh.lms.classroom;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.lms.LmsRows;
import com.kh.lms.role.LmsRole;

/**
 * 반 운영 (4단계): 반 상세·학생 목록, 회차(lms_class_session) 생성, 출결(lms_attendance), 데일리 테스트(lms_daily_test_result).
 * 강사(TEACHER)는 자기 반(lms_class.teacher_userid)만 입력할 수 있다. 상담실장·대표는 모든 반.
 */
@Service
public class ClassService {

    private static final Logger log = LoggerFactory.getLogger(ClassService.class);
    public static final List<String> ATTENDANCE = List.of("PRESENT", "LATE", "ABSENT", "EXCUSED");
    private static final Map<String, DayOfWeek> DAYS = Map.of("MON", DayOfWeek.MONDAY, "TUE", DayOfWeek.TUESDAY, "WED", DayOfWeek.WEDNESDAY,
            "THU", DayOfWeek.THURSDAY, "FRI", DayOfWeek.FRIDAY, "SAT", DayOfWeek.SATURDAY, "SUN", DayOfWeek.SUNDAY);
    private static final String CLASS_COLUMNS = "c.sn, c.name, c.level_code AS levelCode, c.teacher_userid AS teacherUserid, w.name AS teacherName, c.weekdays, c.start_time AS startTime, c.end_time AS endTime, "
            + "c.capacity, c.status, c.legacy_cu_no AS legacyCuNo, c.created_at AS createdAt, "
            + "(SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL) AS members, "
            + "(SELECT COUNT(*) FROM lms_class_session x WHERE x.class_sn = c.sn AND x.status = 'HELD') AS heldSessions, "
            + "(SELECT MIN(x.session_date) FROM lms_class_session x WHERE x.class_sn = c.sn AND x.session_date >= CURDATE() AND x.status = 'PLANNED') AS nextSession";

    private final JdbcTemplate jdbc;

    public ClassService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ------------------------------------------------------------------ 반

    public List<Map<String, Object>> list(String teacherUserid, boolean activeOnly) {
        String sql = "SELECT " + CLASS_COLUMNS + " FROM lms_class c LEFT JOIN wiz_admin w ON w.id = c.teacher_userid WHERE 1=1";
        List<Object> args = new ArrayList<>();
        if (teacherUserid != null) {
            sql += " AND c.teacher_userid = ?";
            args.add(teacherUserid);
        }
        if (activeOnly) {
            sql += " AND c.status = 'ACTIVE'";
        }
        return LmsRows.normalize(jdbc.queryForList(sql + " ORDER BY c.status, c.level_code, c.name", args.toArray()));
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + CLASS_COLUMNS + " FROM lms_class c LEFT JOIN wiz_admin w ON w.id = c.teacher_userid WHERE c.sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(LmsRows.normalize(rows.get(0)));
    }

    public Map<String, Object> detail(long sn) {
        Map<String, Object> c = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "반이 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(c);
        out.put("students", LmsRows.normalize(jdbc.queryForList("SELECT s.sn, s.name, m.id AS onlineId, s.grade, s.school, s.status, s.level_code AS levelCode, cs.joined_at AS joinedAt, g.phone AS guardianPhone, "
                + "(SELECT COUNT(*) FROM lms_attendance a JOIN lms_class_session x ON x.sn = a.session_sn WHERE a.student_sn = s.sn AND x.class_sn = c.sn AND a.status = 'ABSENT') AS absences "
                + "FROM lms_class_student cs JOIN lms_student s ON s.sn = cs.student_sn JOIN lms_class c ON c.sn = cs.class_sn LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn LEFT JOIN wiz_member m ON m.id = s.userid "
                + "WHERE cs.class_sn = ? AND cs.left_at IS NULL ORDER BY s.name", sn)));
        Map<String, Object> sessions = new LinkedHashMap<>();
        for (String k : List.of("PLANNED", "HELD", "CANCELLED")) {
            sessions.put(k, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_class_session WHERE class_sn = ? GROUP BY status", sn)) {
            sessions.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        out.put("sessionCounts", sessions);
        return out;
    }

    @Transactional
    public Map<String, Object> update(long sn, Map<String, Object> b, String actor) {
        Map<String, Object> c = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "반이 없습니다."));
        String name = b.containsKey("name") ? req(b.get("name"), "반 이름", 50) : (String) c.get("name");
        String teacher = b.containsKey("teacherUserid") ? opt(b.get("teacherUserid"), "강사", 30) : (String) c.get("teacherUserid");
        if (teacher != null && jdbc.queryForObject("SELECT COUNT(*) FROM wiz_admin WHERE id = ?", Integer.class, teacher) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "강사 계정이 없습니다: " + teacher);
        }
        String weekdays = b.containsKey("weekdays") ? normalizeWeekdays(b.get("weekdays")) : (String) c.get("weekdays");
        Integer capacity = b.containsKey("capacity") ? (b.get("capacity") == null || String.valueOf(b.get("capacity")).isBlank() ? null : Integer.valueOf(String.valueOf(b.get("capacity")))) : (Integer) c.get("capacity");
        if (capacity != null && capacity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "정원은 1 이상이어야 합니다.");
        }
        jdbc.update("UPDATE lms_class SET name = ?, level_code = ?, teacher_userid = ?, weekdays = ?, start_time = ?, end_time = ?, capacity = ? WHERE sn = ?",
                name, b.containsKey("levelCode") ? upper(opt(b.get("levelCode"), "레벨", 20)) : c.get("levelCode"), teacher, weekdays,
                b.containsKey("startTime") ? opt(b.get("startTime"), "시작", 8) : c.get("startTime"), b.containsKey("endTime") ? opt(b.get("endTime"), "종료", 8) : c.get("endTime"), capacity, sn);
        log.info("class {} updated by {}", sn, actor);
        return detail(sn);
    }

    public static String normalizeWeekdays(Object o) {
        if (o == null || String.valueOf(o).isBlank()) {
            return "";
        }
        List<String> out = new ArrayList<>();
        for (String d : String.valueOf(o).toUpperCase().split("[,\\s]+")) {
            if (d.isBlank()) {
                continue;
            }
            if (!DAYS.containsKey(d)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "요일은 MON,TUE,WED,THU,FRI,SAT,SUN 으로 적습니다: " + d);
            }
            if (!out.contains(d)) {
                out.add(d);
            }
        }
        return String.join(",", out);
    }

    /** 강사는 자기 반만. role 이 TEACHER 가 아니면 통과. */
    public void requireOwnClass(long classSn, LmsRole role, String userid) {
        if (role != LmsRole.TEACHER) {
            return;
        }
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM lms_class WHERE sn = ? AND teacher_userid = ?", Integer.class, classSn, userid);
        if (n == null || n == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 반이 아닙니다.");
        }
    }

    // ------------------------------------------------------------------ 회차

    public List<Map<String, Object>> sessions(long classSn, String from, String to) {
        LocalDate f = from == null || from.isBlank() ? LocalDate.now().withDayOfMonth(1) : parseDate(from, "from");
        LocalDate t = to == null || to.isBlank() ? f.plusMonths(1).minusDays(1) : parseDate(to, "to");
        return LmsRows.normalize(jdbc.queryForList("SELECT x.sn, x.class_sn AS classSn, x.session_no AS sessionNo, x.session_date AS sessionDate, x.start_time AS startTime, x.end_time AS endTime, x.topic, x.material, x.homework_plan AS homeworkPlan, x.status, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn) AS recorded, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'PRESENT') AS present, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'LATE') AS late, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'ABSENT') AS absent, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'EXCUSED') AS excused, "
                + "(SELECT COUNT(DISTINCT d.test_name) FROM lms_daily_test_result d WHERE d.session_sn = x.sn) AS dailyTests "
                + "FROM lms_class_session x WHERE x.class_sn = ? AND x.session_date BETWEEN ? AND ? ORDER BY x.session_date", classSn, f, t));
    }

    /** 요일 규칙으로 기간 내 회차 생성. 이미 있는 날짜는 건너뛴다. @return 생성 수 */
    @Transactional
    public int generateSessions(long classSn, String from, String to, String actor) {
        Map<String, Object> c = find(classSn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "반이 없습니다."));
        LocalDate f = parseDate(from, "from");
        LocalDate t = parseDate(to, "to");
        if (t.isBefore(f) || t.isAfter(f.plusMonths(6))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "기간은 시작일 이후 6개월 이내여야 합니다.");
        }
        Set<DayOfWeek> days = Arrays.stream(String.valueOf(c.get("weekdays")).split(",")).filter(s -> !s.isBlank()).map(DAYS::get).collect(Collectors.toSet());
        if (days.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "반의 수업 요일(weekdays)이 비어 있습니다. 반 정보를 먼저 수정하세요.");
        }
        Set<LocalDate> existing = jdbc.queryForList("SELECT session_date FROM lms_class_session WHERE class_sn = ?", java.sql.Date.class, classSn)
                .stream().map(java.sql.Date::toLocalDate).collect(Collectors.toSet());
        Integer maxNo = jdbc.queryForObject("SELECT COALESCE(MAX(session_no), 0) FROM lms_class_session WHERE class_sn = ?", Integer.class, classSn);
        int no = maxNo;
        int created = 0;
        for (LocalDate d = f; !d.isAfter(t); d = d.plusDays(1)) {
            if (days.contains(d.getDayOfWeek()) && !existing.contains(d)) {
                jdbc.update("INSERT INTO lms_class_session (class_sn, session_no, session_date, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, 'PLANNED')",
                        classSn, ++no, d, c.get("startTime"), c.get("endTime"));
                created++;
            }
        }
        log.info("class {}: {} session(s) generated {}..{} by {}", classSn, created, f, t, actor);
        return created;
    }

    @Transactional
    public Map<String, Object> addSession(long classSn, Map<String, Object> b, String actor) {
        Map<String, Object> c = find(classSn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "반이 없습니다."));
        LocalDate d = parseDate(String.valueOf(b.get("sessionDate")), "sessionDate");
        if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_session WHERE class_sn = ? AND session_date = ?", Integer.class, classSn, d) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "같은 날짜의 회차가 이미 있습니다.");
        }
        Integer maxNo = jdbc.queryForObject("SELECT COALESCE(MAX(session_no), 0) FROM lms_class_session WHERE class_sn = ?", Integer.class, classSn);
        jdbc.update("INSERT INTO lms_class_session (class_sn, session_no, session_date, start_time, end_time, topic, material, homework_plan, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PLANNED')",
                classSn, maxNo + 1, d, b.get("startTime") == null || String.valueOf(b.get("startTime")).isBlank() ? c.get("startTime") : opt(b.get("startTime"), "시작", 8),
                b.get("endTime") == null || String.valueOf(b.get("endTime")).isBlank() ? c.get("endTime") : opt(b.get("endTime"), "종료", 8),
                opt(b.get("topic"), "주제", 200), opt(b.get("material"), "교재·범위", 500), opt(b.get("homeworkPlan"), "숙제 계획", 500));
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return session(sn);
    }

    public Map<String, Object> session(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT x.sn, x.class_sn AS classSn, x.session_no AS sessionNo, x.session_date AS sessionDate, x.start_time AS startTime, x.end_time AS endTime, x.topic, x.material, x.homework_plan AS homeworkPlan, x.status, "
                + "c.name AS className, c.teacher_userid AS teacherUserid FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn WHERE x.sn = ?", sn);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "회차가 없습니다.");
        }
        return LmsRows.normalize(rows.get(0));
    }

    @Transactional
    public Map<String, Object> updateSession(long sn, Map<String, Object> b, String actor) {
        Map<String, Object> x = session(sn);
        String status = b.get("status") == null ? (String) x.get("status") : String.valueOf(b.get("status")).toUpperCase();
        if (!List.of("PLANNED", "HELD", "CANCELLED").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 PLANNED, HELD, CANCELLED 중 하나입니다.");
        }
        jdbc.update("UPDATE lms_class_session SET topic = ?, material = ?, homework_plan = ?, start_time = ?, end_time = ?, status = ? WHERE sn = ?",
                b.containsKey("topic") ? opt(b.get("topic"), "주제", 200) : x.get("topic"), b.containsKey("material") ? opt(b.get("material"), "교재·범위", 500) : x.get("material"),
                b.containsKey("homeworkPlan") ? opt(b.get("homeworkPlan"), "숙제 계획", 500) : x.get("homeworkPlan"),
                b.containsKey("startTime") ? opt(b.get("startTime"), "시작", 8) : x.get("startTime"),
                b.containsKey("endTime") ? opt(b.get("endTime"), "종료", 8) : x.get("endTime"), status, sn);
        return session(sn);
    }

    // ------------------------------------------------------------------ 출결·데일리 테스트

    /** 회차 출석부: 그날 반에 속한 학생(가입일 ≤ 수업일 < 탈퇴일)과 기록된 출결·데일리 테스트. */
    public Map<String, Object> attendanceSheet(long sessionSn) {
        Map<String, Object> x = session(sessionSn);
        Map<String, Object> out = new LinkedHashMap<>(x);
        List<Map<String, Object>> students = LmsRows.normalize(jdbc.queryForList("SELECT s.sn AS studentSn, s.name, m.id AS onlineId, s.grade, s.level_code AS levelCode, a.status, a.note, a.recorded_by AS recordedBy, a.recorded_at AS recordedAt "
                + "FROM lms_class_student cs JOIN lms_student s ON s.sn = cs.student_sn LEFT JOIN wiz_member m ON m.id = s.userid LEFT JOIN lms_attendance a ON a.session_sn = ? AND a.student_sn = s.sn "
                + "WHERE cs.class_sn = ? AND cs.joined_at <= ? AND (cs.left_at IS NULL OR cs.left_at >= ?) ORDER BY s.name", sessionSn, x.get("classSn"), x.get("sessionDate"), x.get("sessionDate")));
        out.put("students", students);
        out.put("dailyTests", LmsRows.normalize(jdbc.queryForList("SELECT sn, student_sn AS studentSn, test_name AS testName, area_code AS areaCode, score, max_score AS maxScore, taken_at AS takenAt, recorded_by AS recordedBy "
                + "FROM lms_daily_test_result WHERE session_sn = ? ORDER BY test_name, student_sn", sessionSn)));
        return out;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> saveAttendance(long sessionSn, List<Map<String, Object>> items, String actor) {
        Map<String, Object> x = session(sessionSn);
        if ("CANCELLED".equals(x.get("status"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "휴강 처리된 회차입니다.");
        }
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "출결 항목(items)이 비어 있습니다.");
        }
        Set<Long> members = ((List<Map<String, Object>>) attendanceSheet(sessionSn).get("students")).stream().map(s -> ((Number) s.get("studentSn")).longValue()).collect(Collectors.toSet());
        for (Map<String, Object> it : items) {
            long studentSn = ((Number) it.get("studentSn")).longValue();
            if (!members.contains(studentSn)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이 회차의 반 학생이 아닙니다: " + studentSn);
            }
            String status = it.get("status") == null ? "" : String.valueOf(it.get("status")).toUpperCase();
            if (!ATTENDANCE.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "출결 상태는 " + ATTENDANCE + " 중 하나입니다.");
            }
            jdbc.update("INSERT INTO lms_attendance (session_sn, student_sn, status, note, recorded_by) VALUES (?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note), recorded_by = VALUES(recorded_by), recorded_at = NOW()",
                    sessionSn, studentSn, status, opt(it.get("note"), "비고", 200), actor);
        }
        jdbc.update("UPDATE lms_class_session SET status = 'HELD' WHERE sn = ? AND status = 'PLANNED'", sessionSn);
        log.info("session {} attendance saved ({} rows) by {}", sessionSn, items.size(), actor);
        return attendanceSheet(sessionSn);
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> saveDailyTest(long sessionSn, Map<String, Object> b, String actor) {
        Map<String, Object> x = session(sessionSn);
        String testName = req(b.get("testName"), "테스트 이름", 100);
        String area = upper(opt(b.get("areaCode"), "영역", 20));
        double max = num(b.get("maxScore"));
        if (max <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "만점(maxScore)은 0 보다 커야 합니다.");
        }
        List<Map<String, Object>> items = (List<Map<String, Object>>) b.get("items");
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "점수 항목(items)이 비어 있습니다.");
        }
        Set<Long> members = ((List<Map<String, Object>>) attendanceSheet(sessionSn).get("students")).stream().map(s -> ((Number) s.get("studentSn")).longValue()).collect(Collectors.toSet());
        jdbc.update("DELETE FROM lms_daily_test_result WHERE session_sn = ? AND test_name = ?", sessionSn, testName);
        int n = 0;
        for (Map<String, Object> it : items) {
            if (it.get("score") == null || String.valueOf(it.get("score")).isBlank()) {
                continue; // 미응시
            }
            long studentSn = ((Number) it.get("studentSn")).longValue();
            if (!members.contains(studentSn)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이 회차의 반 학생이 아닙니다: " + studentSn);
            }
            double score = num(it.get("score"));
            if (score < 0 || score > max) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "점수는 0~" + max + " 범위여야 합니다. (학생 " + studentSn + ")");
            }
            jdbc.update("INSERT INTO lms_daily_test_result (student_sn, session_sn, test_name, area_code, score, max_score, taken_at, recorded_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    studentSn, sessionSn, testName, area, score, max, java.sql.Date.valueOf(String.valueOf(x.get("sessionDate")).substring(0, 10)), actor);
            n++;
        }
        log.info("session {} daily test '{}' saved ({} rows) by {}", sessionSn, testName, n, actor);
        return attendanceSheet(sessionSn);
    }

    /** 지정일 회차. 대시보드와 기존 호출자의 응답 형식을 유지한다. */
    public List<Map<String, Object>> sessionsOn(LocalDate date, String teacherUserid) {
        return sessionsBetween(date, date, teacherUserid);
    }

    /** 출석부 기간 조회. 달력 한 달을 넘는 요청은 제한하고, 과거 인원은 수업일의 반 배정 이력으로 계산한다. */
    public List<Map<String, Object>> sessionsBetween(LocalDate from, LocalDate to, String teacherUserid) {
        requireAttendanceRange(from, to);
        String sql = "SELECT x.sn, x.class_sn AS classSn, c.name AS className, c.teacher_userid AS teacherUserid, w.name AS teacherName, x.start_time AS startTime, x.end_time AS endTime, "
                + "x.session_no AS sessionNo, x.session_date AS sessionDate, x.status, x.topic, "
                + "(SELECT COUNT(DISTINCT cs.student_sn) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.joined_at <= x.session_date AND (cs.left_at IS NULL OR cs.left_at >= x.session_date)) AS members, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn) AS recorded, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'PRESENT') AS present, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'LATE') AS late, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'ABSENT') AS absent, "
                + "(SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn AND a.status = 'EXCUSED') AS excused "
                + "FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn LEFT JOIN wiz_admin w ON w.id = c.teacher_userid WHERE x.session_date BETWEEN ? AND ?";
        List<Object> args = new ArrayList<>(List.of(from, to));
        if (teacherUserid != null) {
            sql += " AND c.teacher_userid = ?";
            args.add(teacherUserid);
        }
        return LmsRows.normalize(jdbc.queryForList(sql + " ORDER BY x.session_date, x.start_time, c.name", args.toArray()));
    }

    /** 기간 내 회차에 실제 배정된 학생별 출결. 휴강은 출석 대상에서 제외한다. */
    public List<Map<String, Object>> attendanceByStudent(LocalDate from, LocalDate to, String teacherUserid) {
        requireAttendanceRange(from, to);
        String sql = "SELECT c.sn AS classSn, c.name AS className, s.sn AS studentSn, s.name, m.id AS onlineId, "
                + "COUNT(DISTINCT x.sn) AS sessions, COUNT(DISTINCT a.sn) AS recorded, "
                + "COUNT(DISTINCT CASE WHEN a.status = 'PRESENT' THEN a.sn END) AS present, "
                + "COUNT(DISTINCT CASE WHEN a.status = 'LATE' THEN a.sn END) AS late, "
                + "COUNT(DISTINCT CASE WHEN a.status = 'ABSENT' THEN a.sn END) AS absent, "
                + "COUNT(DISTINCT CASE WHEN a.status = 'EXCUSED' THEN a.sn END) AS excused "
                + "FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn "
                + "JOIN lms_class_student cs ON cs.class_sn = c.sn AND cs.joined_at <= x.session_date AND (cs.left_at IS NULL OR cs.left_at >= x.session_date) "
                + "JOIN lms_student s ON s.sn = cs.student_sn LEFT JOIN wiz_member m ON m.id = s.userid "
                + "LEFT JOIN lms_attendance a ON a.session_sn = x.sn AND a.student_sn = s.sn "
                + "WHERE x.session_date BETWEEN ? AND ? AND x.status <> 'CANCELLED'";
        List<Object> args = new ArrayList<>(List.of(from, to));
        if (teacherUserid != null) {
            sql += " AND c.teacher_userid = ?";
            args.add(teacherUserid);
        }
        sql += " GROUP BY c.sn, c.name, s.sn, s.name, m.id ORDER BY c.name, s.name";
        return LmsRows.normalize(jdbc.queryForList(sql, args.toArray()));
    }

    private static void requireAttendanceRange(LocalDate from, LocalDate to) {
        if (to.isBefore(from) || to.isAfter(from.plusDays(30))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "출석부 조회 기간은 최대 31일입니다.");
        }
    }

    // ------------------------------------------------------------------ helpers

    public static LocalDate parseDate(String s, String label) {
        try {
            return LocalDate.parse(s.strip());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " 은 YYYY-MM-DD 형식이어야 합니다.");
        }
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

    private static double num(Object o) {
        try {
            return o instanceof Number n ? n.doubleValue() : Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "숫자가 아닙니다: " + o);
        }
    }
}
