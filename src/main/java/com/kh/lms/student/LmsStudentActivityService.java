package com.kh.lms.student;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Account-linked LMS activity for the legacy student detail screen. */
@Service
public class LmsStudentActivityService {

    private final JdbcTemplate jdbc;

    public LmsStudentActivityService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> byUserid(String userid) {
        if (userid == null || userid.isBlank()) {
            return List.of();
        }
        return jdbc.queryForList("""
                SELECT activityDate, category, activity, result FROM (
                  SELECT CONCAT(DATE_FORMAT(x.session_date, '%Y-%m-%d'), ' ', COALESCE(TIME_FORMAT(x.start_time, '%H:%i'), '시간 미등록')) AS activityDate,
                         '출결' AS category,
                         CONCAT_WS(' · ', c.name, CONCAT(x.session_no, '회차'), NULLIF(x.topic, '')) AS activity,
                         CONCAT(CASE a.status WHEN 'PRESENT' THEN '출석' WHEN 'LATE' THEN '지각'
                              WHEN 'ABSENT' THEN '결석' WHEN 'EXCUSED' THEN '공결' ELSE a.status END,
                              ' · 입력 ', DATE_FORMAT(a.recorded_at, '%Y-%m-%d %H:%i')) AS result,
                         a.sn AS activitySn
                    FROM lms_attendance a
                    JOIN lms_student s ON s.sn = a.student_sn
                    JOIN lms_class_session x ON x.sn = a.session_sn
                    JOIN lms_class c ON c.sn = x.class_sn
                   WHERE s.userid = ?
                  UNION ALL
                  SELECT DATE_FORMAT(d.taken_at, '%Y-%m-%d'), '데일리 테스트',
                         CONCAT_WS(' · ', d.test_name, NULLIF(d.area_code, '')),
                         CONCAT(d.score, ' / ', d.max_score), d.sn
                    FROM lms_daily_test_result d
                    JOIN lms_student s ON s.sn = d.student_sn
                   WHERE s.userid = ?
                  UNION ALL
                  SELECT DATE_FORMAT(COALESCE(a.submitted_at, a.assigned_at), '%Y-%m-%d'), '숙제', h.title,
                         CASE a.status WHEN 'ASSIGNED' THEN IF(a.due_at < NOW(), '마감 지남', '미제출')
                              WHEN 'SUBMITTED' THEN '제출' WHEN 'REVIEWED' THEN '검토 완료'
                              WHEN 'COMPLETED' THEN '피드백 완료' ELSE a.status END, a.sn
                    FROM lms_homework_assignment a
                    JOIN lms_student s ON s.sn = a.student_sn
                    JOIN lms_homework h ON h.sn = a.homework_sn
                   WHERE s.userid = ?
                  UNION ALL
                  SELECT DATE_FORMAT(r.created_at, '%Y-%m-%d'), '리포트',
                         CONCAT(r.period_from, ' ~ ', r.period_to),
                         CASE r.status WHEN 'DRAFT' THEN '초안' WHEN 'APPROVED' THEN '승인'
                              WHEN 'SENT' THEN '발송' WHEN 'FAILED' THEN '발송 실패' ELSE r.status END, r.sn
                    FROM lms_report r
                    JOIN lms_student s ON s.sn = r.student_sn
                   WHERE s.userid = ?
                ) activities
                ORDER BY activityDate DESC, activitySn DESC
                LIMIT 100
                """, userid, userid, userid, userid);
    }
}
