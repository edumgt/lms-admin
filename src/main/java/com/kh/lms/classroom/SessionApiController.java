package com.kh.lms.classroom;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 회차·출석부 (요구사항 2-4 강사 화면). TEACHER 는 자기 반만.
 * GET   /api/sessions?date=YYYY-MM-DD[&mine=true]   그날 회차 (출결 입력 여부)
 * GET   /api/sessions/{sn}/attendance               출석부 (학생·출결·데일리 테스트)
 * PUT   /api/sessions/{sn}/attendance {items:[{studentSn,status,note?}]}
 * PUT   /api/sessions/{sn}/daily-tests {testName, areaCode?, maxScore, items:[{studentSn, score}]}
 * PATCH /api/sessions/{sn} {status?, topic?, material?, homeworkPlan?}
 */
@RestController
@RequestMapping("/api/sessions")
public class SessionApiController {

    private final ClassService classes;
    private final ApiSupport api;

    public SessionApiController(ClassService classes, ApiSupport api) {
        this.classes = classes;
        this.api = api;
    }

    @GetMapping
    public List<Map<String, Object>> on(HttpServletRequest request, @RequestParam(required = false) String date, @RequestParam(defaultValue = "false") boolean mine) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        LocalDate d = date == null || date.isBlank() ? LocalDate.now() : ClassService.parseDate(date, "date");
        String teacher = mine || role == LmsRole.TEACHER ? api.claims(request).getSubject() : null;
        return classes.sessionsOn(d, teacher);
    }

    @GetMapping("/{sn}/attendance")
    public Map<String, Object> sheet(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, api.claims(request).getSubject());
        return classes.attendanceSheet(sn);
    }

    public record AttendanceRequest(List<Map<String, Object>> items) {
    }

    @PutMapping("/{sn}/attendance")
    public Map<String, Object> saveAttendance(HttpServletRequest request, @PathVariable long sn, @RequestBody AttendanceRequest body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, api.claims(request).getSubject());
        return classes.saveAttendance(sn, body == null ? null : body.items(), api.claims(request).getSubject());
    }

    @PutMapping("/{sn}/daily-tests")
    public Map<String, Object> saveDailyTest(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, api.claims(request).getSubject());
        return classes.saveDailyTest(sn, body == null ? Map.of() : body, api.claims(request).getSubject());
    }

    @PatchMapping("/{sn}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, api.claims(request).getSubject());
        return classes.updateSession(sn, body == null ? Map.of() : body, api.claims(request).getSubject());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
