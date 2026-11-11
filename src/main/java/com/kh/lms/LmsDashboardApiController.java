package com.kh.lms;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kh.api.ApiSupport;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/** 대시보드 LMS 요약 (오늘 할 일): 오늘 접수 · 채점 대기 · 진단 확정 대기 · 오늘 출결 미입력 반 · 재원생. 강사는 자기 반 기준. */
@RestController
public class LmsDashboardApiController {

    private final JdbcTemplate jdbc;
    private final ApiSupport api;

    public LmsDashboardApiController(JdbcTemplate jdbc, ApiSupport api) {
        this.jdbc = jdbc;
        this.api = api;
    }

    @GetMapping("/api/dashboard/lms")
    public Map<String, Object> lms(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        String me = api.claims(request).getSubject();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("role", role.name());
        if (role != LmsRole.TEACHER) {
            out.put("intakesToday", count("SELECT COUNT(*) FROM lms_intake WHERE created_at >= CURDATE()"));
            out.put("intakesOpen", count("SELECT COUNT(*) FROM lms_intake WHERE status = 'RECEIVED'"));
            out.put("attemptsToScore", count("SELECT COUNT(*) FROM lms_test_attempt WHERE status = 'SUBMITTED'"));
            out.put("diagnosesDraft", count("SELECT COUNT(*) FROM lms_diagnosis WHERE status = 'DRAFT'"));
            out.put("enrolled", count("SELECT COUNT(*) FROM lms_student WHERE status = 'ENROLLED'"));
            out.put("sessionsToday", count("SELECT COUNT(*) FROM lms_class_session WHERE session_date = CURDATE() AND status <> 'CANCELLED'"));
            out.put("attendancePending", count("SELECT COUNT(*) FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn WHERE x.session_date = CURDATE() AND x.status <> 'CANCELLED' "
                    + "AND (SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn) < (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL)"));
            out.put("homeworkToReview", count("SELECT COUNT(*) FROM lms_homework_assignment WHERE status = 'SUBMITTED'"));
            out.put("reportsToApprove", count("SELECT COUNT(*) FROM lms_report WHERE status = 'DRAFT'"));
            out.put("aiFailed", count("SELECT COUNT(*) FROM lms_ai_job WHERE status IN ('FAILED','DEAD')"));
        } else {
            out.put("myClasses", jdbc.queryForObject("SELECT COUNT(*) FROM lms_class WHERE teacher_userid = ? AND status = 'ACTIVE'", Integer.class, me));
            out.put("myStudents", jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_student cs JOIN lms_class c ON c.sn = cs.class_sn WHERE c.teacher_userid = ? AND cs.left_at IS NULL", Integer.class, me));
            out.put("sessionsToday", jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn WHERE c.teacher_userid = ? AND x.session_date = CURDATE() AND x.status <> 'CANCELLED'", Integer.class, me));
            out.put("attendancePending", jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_session x JOIN lms_class c ON c.sn = x.class_sn WHERE c.teacher_userid = ? AND x.session_date = CURDATE() AND x.status <> 'CANCELLED' "
                    + "AND (SELECT COUNT(*) FROM lms_attendance a WHERE a.session_sn = x.sn) < (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL)", Integer.class, me));
        }
        return out;
    }

    private Integer count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
