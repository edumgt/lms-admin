package com.kh.lms.student;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.role.LmsRole;
import com.kh.lms.role.TeacherScope;

import jakarta.servlet.http.HttpServletRequest;

/**
 * LMS 학생 관리 (4단계). 조회는 TEACHER 포함(담당 반 학생만 — {@link TeacherScope}), 변경은 COUNSELOR 이상.
 * GET  /api/lms-students?status=&levelCode=&classSn=&q=&page=&size=   GET /api/lms-students/stats   GET /api/lms-students/accounts?q=
 * GET  /api/lms-students/{sn}      POST /api/lms-students {name, guardianPhone, guardianName?, school?, grade?, phone?, status?, memo?, source?}
 * PUT  /api/lms-students/{sn}      PUT /api/lms-students/{sn}/guardian      PUT /api/lms-students/{sn}/class {classSn|null}
 * POST /api/lms-students/{sn}/counsel-notes {channel?, note}
 */
@RestController
@RequestMapping("/api/lms-students")
public class LmsStudentApiController {

    private final LmsStudentService students;
    private final ApiSupport api;
    private final TeacherScope scope;

    public LmsStudentApiController(LmsStudentService students, ApiSupport api, TeacherScope scope) {
        this.students = students;
        this.api = api;
        this.scope = scope;
    }

    /** 강사면 userid(담당 반으로 범위 제한), 아니면 null. */
    private String teacher(HttpServletRequest request, LmsRole role) {
        return TeacherScope.of(role, actor(request));
    }

    @GetMapping
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(required = false) String levelCode,
            @RequestParam(required = false) Long classSn, @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return students.list(status, levelCode, classSn, q, page, size, teacher(request, role));
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return students.stats(teacher(request, role));
    }

    @GetMapping("/accounts")
    public List<Map<String, Object>> accounts(HttpServletRequest request, @RequestParam(required = false) String q) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return students.searchAccounts(q);
    }

    @GetMapping("/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        scope.requireStudent(sn, teacher(request, role));
        return students.detail(sn);
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return students.create(body == null ? Map.of() : body, actor(request));
    }

    @PutMapping("/{sn}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return students.update(sn, body == null ? Map.of() : body, actor(request));
    }

    @PutMapping("/{sn}/guardian")
    public Map<String, Object> guardian(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return students.updateGuardian(sn, body == null ? Map.of() : body, actor(request));
    }

    public record ClassRequest(Long classSn) {
    }

    @PutMapping("/{sn}/class")
    public Map<String, Object> moveClass(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) ClassRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return students.moveClass(sn, body == null ? null : body.classSn(), actor(request));
    }

    public record NoteRequest(String channel, String note) {
    }

    @PostMapping("/{sn}/counsel-notes")
    public Map<String, Object> note(HttpServletRequest request, @PathVariable long sn, @RequestBody NoteRequest body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        scope.requireStudent(sn, teacher(request, role));
        return students.addCounselNote(sn, body == null ? null : body.channel(), body == null ? null : body.note(), actor(request));
    }

    private String actor(HttpServletRequest request) {
        return api.claims(request).getSubject();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
