package com.kh.lms.student;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.kh.lms.LmsRows;

/** Read-only account view matching the student site's My Page data. */
@Service
public class LmsStudentMypageService {

    private final JdbcTemplate jdbc;

    public LmsStudentMypageService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> byUserid(String userid) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (userid == null || userid.isBlank()) {
            return out;
        }

        Map<String, Object> purchases = new LinkedHashMap<>();
        // Keep the source and columns aligned with lms-student /api/me/purchases.
        purchases.put("courses", LmsRows.normalize(jdbc.queryForList("""
                SELECT a.attcode AS orderId, a.leccode AS id, a.lecname AS name,
                       COALESCE(a.total_price, a.lec_price, 0) AS price,
                       DATE_FORMAT(COALESCE(a.pay_date, a.order_date), '%Y-%m-%d') AS date,
                       DATE_FORMAT(a.sdate, '%Y-%m-%d') AS startDate,
                       DATE_FORMAT(a.edate, '%Y-%m-%d') AS endDate, a.status
                  FROM wiz_lecatt a WHERE a.memid = ?
                 ORDER BY COALESCE(a.pay_date, a.order_date) DESC
                """, userid)));
        purchases.put("tests", LmsRows.normalize(jdbc.queryForList("""
                SELECT CAST(t.orderid AS CHAR) AS orderId, t.testcode AS id, t.testname AS name,
                       COALESCE(t.total_price, t.test_price, 0) AS price,
                       LEFT(COALESCE(t.pay_date, t.order_date), 10) AS date, t.status
                  FROM wiz_test_order t WHERE t.memid = ?
                 ORDER BY COALESCE(t.pay_date, t.order_date) DESC
                """, userid)));
        purchases.put("books", LmsRows.normalize(jdbc.queryForList("""
                SELECT b.orderid AS orderId, b.prdcode AS id, b.prdname AS name,
                       COALESCE(b.prdprice, 0) * COALESCE(b.amount, 1) AS price,
                       DATE_FORMAT(b.wdate, '%Y-%m-%d') AS date, b.amount, b.status
                  FROM wiz_basket b
                 WHERE b.opttitle7 = ? AND b.prdtype = 'P' AND b.userdel = 'N'
                 ORDER BY b.wdate DESC
                """, userid)));
        out.put("purchases", purchases);

        List<Map<String, Object>> students = jdbc.queryForList("""
                SELECT s.sn, s.name, s.school, s.grade, s.status, s.level_code AS levelCode,
                       s.enrolled_at AS enrolledAt, c.name AS className, c.weekdays,
                       TIME_FORMAT(c.start_time, '%H:%i') AS startTime,
                       TIME_FORMAT(c.end_time, '%H:%i') AS endTime,
                       w.name AS teacherName
                  FROM lms_student s
                  LEFT JOIN lms_class c ON c.sn = s.class_sn
                  LEFT JOIN wiz_admin w ON w.id = c.teacher_userid
                 WHERE s.userid = ? ORDER BY s.sn DESC LIMIT 1
                """, userid);
        out.put("linked", !students.isEmpty());
        if (students.isEmpty()) {
            return out;
        }
        Map<String, Object> student = LmsRows.normalize(students.get(0));
        long sn = ((Number) student.get("sn")).longValue();
        out.put("student", student);
        out.put("today", LocalDate.now(ZoneId.of("Asia/Seoul")).toString());

        Map<String, Object> attendance30d = new LinkedHashMap<>();
        for (String status : List.of("PRESENT", "LATE", "ABSENT", "EXCUSED")) {
            attendance30d.put(status, 0);
        }
        for (Map<String, Object> row : jdbc.queryForList("""
                SELECT a.status, COUNT(*) AS cnt FROM lms_attendance a
                  JOIN lms_class_session x ON x.sn = a.session_sn
                 WHERE a.student_sn = ? AND x.session_date >= CURDATE() - INTERVAL 30 DAY
                 GROUP BY a.status
                """, sn)) {
            attendance30d.put(String.valueOf(row.get("status")), ((Number) row.get("cnt")).intValue());
        }
        out.put("attendance30d", attendance30d);

        out.put("sessions", LmsRows.normalize(jdbc.queryForList("""
                SELECT x.sn, x.session_date AS sessionDate,
                       TIME_FORMAT(x.start_time, '%H:%i') AS startTime,
                       TIME_FORMAT(x.end_time, '%H:%i') AS endTime,
                       x.session_no AS sessionNo,
                       x.topic, x.material, x.homework_plan AS homeworkPlan,
                       x.status AS sessionStatus, c.name AS className, a.status, a.note,
                       a.recorded_at AS recordedAt
                  FROM lms_class_session x
                  JOIN lms_class c ON c.sn = x.class_sn
                  LEFT JOIN lms_attendance a ON a.session_sn = x.sn AND a.student_sn = ?
                 WHERE a.sn IS NOT NULL OR EXISTS (
                       SELECT 1 FROM lms_class_student m
                        WHERE m.class_sn = x.class_sn AND m.student_sn = ?
                          AND m.joined_at <= x.session_date
                          AND (m.left_at IS NULL OR x.session_date < m.left_at))
                 ORDER BY x.session_date DESC, x.start_time DESC, x.sn DESC LIMIT 500
                """, sn, sn)));
        out.put("dailyTests", LmsRows.normalize(jdbc.queryForList("""
                SELECT sn, test_name AS testName, area_code AS areaCode, score,
                       max_score AS maxScore, taken_at AS takenAt
                  FROM lms_daily_test_result WHERE student_sn = ?
                 ORDER BY taken_at DESC, sn DESC LIMIT 200
                """, sn)));

        List<Map<String, Object>> diagnoses = LmsRows.normalize(jdbc.queryForList("""
                SELECT d.recommend_level AS level, d.summary_text AS summaryText,
                       d.weak_areas AS weakAreasJson, d.confirmed_at AS confirmedAt,
                       lt.title AS testTitle, t.submitted_at AS takenAt
                  FROM lms_diagnosis d
                  LEFT JOIN lms_test_attempt t ON t.sn = d.attempt_sn
                  LEFT JOIN lms_level_test lt ON lt.sn = t.test_sn
                 WHERE d.student_sn = ? AND d.status = 'CONFIRMED'
                 ORDER BY d.sn DESC LIMIT 1
                """, sn));
        out.put("diagnosis", diagnoses.isEmpty() ? null : diagnoses.get(0));

        Map<String, Object> homeworkCounts = jdbc.queryForMap("""
                SELECT COUNT(*) AS todo,
                       COALESCE(SUM(due_at IS NOT NULL AND due_at < NOW()), 0) AS overdue,
                       COALESCE(SUM(due_at IS NOT NULL AND due_at >= NOW()
                                    AND due_at < NOW() + INTERVAL 48 HOUR), 0) AS dueSoon
                  FROM lms_homework_assignment
                 WHERE student_sn = ? AND status = 'ASSIGNED'
                """, sn);
        out.put("homeworkCounts", homeworkCounts);
        out.put("homework", LmsRows.normalize(jdbc.queryForList("""
                SELECT a.sn, a.status, a.assigned_at AS assignedAt, a.due_at AS dueAt,
                       a.submitted_at AS submittedAt, a.score, a.max_score AS maxScore,
                       a.answers AS answersJson, h.title, h.area_code AS areaCode,
                       h.content AS contentJson, f.status AS feedbackStatus,
                       f.final_text AS feedbackText,
                       (a.status = 'ASSIGNED' AND a.due_at IS NOT NULL AND a.due_at < NOW()) AS overdue,
                       (a.submitted_at IS NOT NULL AND a.due_at IS NOT NULL
                        AND a.submitted_at > a.due_at) AS late,
                       JSON_LENGTH(JSON_EXTRACT(h.content, '$.items')) AS itemCount
                  FROM lms_homework_assignment a
                  JOIN lms_homework h ON h.sn = a.homework_sn
                  LEFT JOIN lms_homework_feedback f ON f.assignment_sn = a.sn
                 WHERE a.student_sn = ?
                 ORDER BY FIELD(a.status, 'ASSIGNED', 'SUBMITTED', 'REVIEWED', 'COMPLETED'),
                          a.due_at IS NULL, a.due_at, a.sn DESC LIMIT 200
                """, sn)));
        out.put("reports", LmsRows.normalize(jdbc.queryForList("""
                SELECT r.sn, r.period_from AS periodFrom, r.period_to AS periodTo,
                       r.status, r.final_text AS finalText, r.approved_at AS approvedAt,
                       r.viewed_at AS viewedAt, r.created_at AS createdAt
                  FROM lms_report r WHERE r.student_sn = ?
                 ORDER BY r.period_to DESC, r.sn DESC LIMIT 100
                """, sn)));
        return out;
    }
}
