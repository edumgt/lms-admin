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
import com.kh.lms.homework.HomeworkService;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 회차·출석부 (요구사항 2-4 강사 화면). TEACHER 는 자기 반만.
 * GET   /api/sessions?date=YYYY-MM-DD[&mine=true] 또는 ?from=YYYY-MM-DD&to=YYYY-MM-DD   회차·출결 집계
 * GET   /api/sessions/students?from=YYYY-MM-DD&to=YYYY-MM-DD   기간별 학생 출결
 * GET   /api/sessions/{sn}/attendance               출석부 (학생·출결·데일리 테스트)
 * PUT   /api/sessions/{sn}/attendance {items:[{studentSn,status,note?}]}
 * PUT   /api/sessions/{sn}/daily-tests {testName, areaCode?, maxScore, items:[{studentSn, score}]}
 * PATCH /api/sessions/{sn} {status?, topic?, material?, homeworkPlan?}
 * GET   /api/sessions/{sn}/homework                 이 회차 숙제 (계획 + 배포·제출 현황)   POST {homeworkSn, dueAt?} 반 전체 배포
 */
@RestController
@RequestMapping("/api/sessions")
public class SessionApiController {

    private final ClassService classes;
    private final ApiSupport api;
    private final HomeworkService homework;

    public SessionApiController(ClassService classes, ApiSupport api, HomeworkService homework) {
        this.classes = classes;
        this.api = api;
        this.homework = homework;
    }

    /** 이 회차 숙제: 숙제 계획 + 수업일~다음 수업 전까지 이 반에 배포된 숙제와 제출 현황. */
    @GetMapping("/{sn}/homework")
    public Map<String, Object> homework(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, api.claims(request).getSubject());
        return homework.sessionHomework(sn);
    }

    public record SessionHomeworkRequest(Long homeworkSn, String dueAt) {
    }

    /** 승인된 숙제 세트를 이 회차 숙제로 반 전체에 배포 (마감 기본값: 다음 수업일 09:00). */
    @org.springframework.web.bind.annotation.PostMapping("/{sn}/homework")
    public Map<String, Object> assignHomework(HttpServletRequest request, @PathVariable long sn, @RequestBody SessionHomeworkRequest body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> x = classes.session(sn);
        String me = api.claims(request).getSubject();
        classes.requireOwnClass(((Number) x.get("classSn")).longValue(), role, me);
        if (body == null || body.homeworkSn() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "homeworkSn 이 필요합니다.");
        }
        homework.requireHomeworkAccess(body.homeworkSn(), com.kh.lms.role.TeacherScope.of(role, me), false);
        return homework.assignForSession(sn, body.homeworkSn(), body.dueAt(), me);
    }

    @GetMapping
    public List<Map<String, Object>> on(HttpServletRequest request, @RequestParam(required = false) String date,
            @RequestParam(required = false) String from, @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "false") boolean mine) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        String teacher = mine || role == LmsRole.TEACHER ? api.claims(request).getSubject() : null;
        if ((from != null && !from.isBlank()) || (to != null && !to.isBlank())) {
            if (from == null || from.isBlank() || to == null || to.isBlank()) {
                throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "from과 to를 함께 지정하세요.");
            }
            return classes.sessionsBetween(ClassService.parseDate(from, "from"), ClassService.parseDate(to, "to"), teacher);
        }
        LocalDate d = date == null || date.isBlank() ? LocalDate.now() : ClassService.parseDate(date, "date");
        return classes.sessionsOn(d, teacher);
    }

    @GetMapping("/students")
    public List<Map<String, Object>> students(HttpServletRequest request, @RequestParam String from, @RequestParam String to,
            @RequestParam(defaultValue = "false") boolean mine) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        String teacher = mine || role == LmsRole.TEACHER ? api.claims(request).getSubject() : null;
        return classes.attendanceByStudent(ClassService.parseDate(from, "from"), ClassService.parseDate(to, "to"), teacher);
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
