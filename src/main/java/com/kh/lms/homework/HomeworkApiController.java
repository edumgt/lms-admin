package com.kh.lms.homework;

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
 * 숙제·오답 피드백 (요구사항 2-4/2-6). TEACHER 포함(담당 반 학생만), COUNSELOR/OWNER 전체.
 * GET  /api/homework?status=&source=&q=&page=&size=   GET /api/homework/stats   GET /api/homework/{sn}
 * POST /api/homework {title, areaCode?, items:[{question, choices?, answer?, explanation?}]}   PUT /api/homework/{sn}   POST /api/homework/{sn}/approve
 * POST /api/homework/ai {diagnosisSn? | studentSn?, areaCode?, count?}   POST /api/homework/{sn}/assign {classSn?, studentSns?, dueAt?}
 * GET  /api/homework/assignments?studentSn=&classSn=&status=&homeworkSn=&page=&size=   GET /api/homework/assignments/{sn}
 * POST /api/homework/assignments/{sn}/submit {answers:[{no, answer}]}   POST …/review {corrects?:{no:bool}, score?}
 * POST …/feedback (AI 초안 요청)   PUT …/feedback {finalText?, publish?}
 */
@RestController
@RequestMapping("/api/homework")
public class HomeworkApiController {

    private final HomeworkService homework;
    private final ApiSupport api;
    private final TeacherScope scope;

    public HomeworkApiController(HomeworkService homework, ApiSupport api, TeacherScope scope) {
        this.homework = homework;
        this.api = api;
        this.scope = scope;
    }

    /** 강사면 userid(담당 반으로 범위 제한), 아니면 null. */
    private String teacher(HttpServletRequest request, LmsRole role) {
        return TeacherScope.of(role, actor(request));
    }

    @GetMapping
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(required = false) String source,
            @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return homework.list(status, source, q, page, size, teacher(request, role));
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return homework.stats(teacher(request, role));
    }

    @GetMapping("/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        homework.requireHomeworkAccess(sn, teacher(request, role), false);
        return homework.detail(sn, teacher(request, role));
    }

    /** 마감 지난 미제출 숙제를 보호자에게 알림 (배포 건당 1회). 강사는 담당 반만. */
    @PostMapping("/overdue/notify")
    public Map<String, Object> notifyOverdue(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return homework.notifyOverdue(teacher(request, role), actor(request));
    }

    public record CreateRequest(String title, String areaCode, List<Map<String, Object>> items) {
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody CreateRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return homework.create(body == null ? null : body.title(), body == null ? null : body.areaCode(), body == null ? null : body.items(), actor(request));
    }

    @PutMapping("/{sn}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        homework.requireHomeworkAccess(sn, teacher(request, role), true);
        homework.update(sn, body == null ? Map.of() : body, actor(request));
        return homework.detail(sn, teacher(request, role));
    }

    @PostMapping("/{sn}/approve")
    public Map<String, Object> approve(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        homework.requireHomeworkAccess(sn, teacher(request, role), true);
        homework.approve(sn, actor(request));
        return homework.detail(sn, teacher(request, role));
    }

    public record AiRequest(Long diagnosisSn, Long studentSn, String areaCode, Integer count) {
    }

    @PostMapping("/ai")
    public Map<String, Object> ai(HttpServletRequest request, @RequestBody AiRequest body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        if (body != null && body.diagnosisSn() != null) {
            // 진단서로 요청하면 그 진단서의 학생이 담당 반 학생이어야 한다 (없는 진단서는 서비스가 404)
            Long diagStudent = homework.diagnosisStudent(body.diagnosisSn());
            if (diagStudent != null) {
                scope.requireStudent(diagStudent, teacher(request, role));
            }
        } else if (body != null && body.studentSn() != null) {
            homework.requireStudentAccess(body.studentSn(), role, actor(request));
        }
        return homework.generateAi(body == null ? null : body.diagnosisSn(), body == null ? null : body.studentSn(), body == null ? null : body.areaCode(),
                body == null || body.count() == null ? 5 : body.count(), actor(request));
    }

    public record AssignRequest(Long classSn, List<Long> studentSns, String dueAt) {
    }

    @PostMapping("/{sn}/assign")
    public Map<String, Object> assign(HttpServletRequest request, @PathVariable long sn, @RequestBody AssignRequest body) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        homework.requireHomeworkAccess(sn, teacher(request, role), false);
        if (body != null && body.classSn() != null) {
            scope.requireClass(body.classSn(), teacher(request, role));
        }
        if (body != null && body.studentSns() != null) {
            for (Long s : body.studentSns()) {
                homework.requireStudentAccess(s, role, actor(request));
            }
        }
        int n = homework.assign(sn, body == null ? null : body.classSn(), body == null ? null : body.studentSns(), body == null ? null : body.dueAt(), actor(request));
        return Map.of("assigned", n);
    }

    @GetMapping("/assignments")
    public Map<String, Object> assignments(HttpServletRequest request, @RequestParam(required = false) Long studentSn, @RequestParam(required = false) Long classSn,
            @RequestParam(required = false) String status, @RequestParam(required = false) Long homeworkSn,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return homework.listAssignments(studentSn, classSn, status, homeworkSn, page, size, teacher(request, role));
    }

    @GetMapping("/assignments/{sn}")
    public Map<String, Object> assignment(HttpServletRequest request, @PathVariable long sn) {
        guard(request, sn);
        return homework.assignment(sn);
    }

    public record SubmitRequest(List<Map<String, Object>> answers) {
    }

    @PostMapping("/assignments/{sn}/submit")
    public Map<String, Object> submit(HttpServletRequest request, @PathVariable long sn, @RequestBody SubmitRequest body) {
        guard(request, sn);
        return homework.submit(sn, body == null ? null : body.answers(), actor(request));
    }

    @PostMapping("/assignments/{sn}/review")
    public Map<String, Object> review(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) Map<String, Object> body) {
        guard(request, sn);
        return homework.review(sn, body == null ? Map.of() : body, actor(request));
    }

    @PostMapping("/assignments/{sn}/feedback")
    public Map<String, Object> requestFeedback(HttpServletRequest request, @PathVariable long sn) {
        guard(request, sn);
        return homework.requestFeedback(sn, actor(request));
    }

    public record FeedbackRequest(String finalText, Boolean publish) {
    }

    @PutMapping("/assignments/{sn}/feedback")
    public Map<String, Object> finalizeFeedback(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) FeedbackRequest body) {
        guard(request, sn);
        return homework.finalizeFeedback(sn, body == null ? null : body.finalText(), body != null && Boolean.TRUE.equals(body.publish()), actor(request));
    }

    private void guard(HttpServletRequest request, long assignmentSn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> a = homework.assignment(assignmentSn);
        homework.requireStudentAccess(((Number) a.get("studentSn")).longValue(), role, actor(request));
    }

    private String actor(HttpServletRequest request) {
        return api.claims(request).getSubject();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
