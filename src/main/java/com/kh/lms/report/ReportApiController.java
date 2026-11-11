package com.kh.lms.report;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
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
import com.kh.lms.classroom.ClassService;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 학부모 리포트 (요구사항 2-5). 조회 TEACHER 포함, 생성·승인·발송은 COUNSELOR 이상.
 * GET  /api/reports?status=&q=&studentSn=&page=&size=   GET /api/reports/stats   GET /api/reports/{sn}
 * POST /api/reports/generate {studentSn | classSn, from, to}   GET /api/reports/preview?studentSn=&from=&to= (집계만)
 * PUT  /api/reports/{sn}/text {finalText}   POST /api/reports/{sn}/approve {finalText?}   POST /api/reports/{sn}/send   POST /api/reports/{sn}/regenerate
 * GET  /api/reports/schedules   PUT /api/reports/schedules/{studentSn} {weekdays, runTime, active}
 */
@RestController
@RequestMapping("/api/reports")
public class ReportApiController {

    private final ReportService reports;
    private final ApiSupport api;

    public ReportApiController(ReportService reports, ApiSupport api) {
        this.reports = reports;
        this.api = api;
    }

    @GetMapping
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(required = false) String q,
            @RequestParam(required = false) Long studentSn, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.list(status, q, studentSn, page, size);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.stats();
    }

    @GetMapping("/preview")
    public Map<String, Object> preview(HttpServletRequest request, @RequestParam long studentSn, @RequestParam String from, @RequestParam String to) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.buildMetrics(studentSn, ClassService.parseDate(from, "from"), ClassService.parseDate(to, "to"));
    }

    @GetMapping("/schedules")
    public List<Map<String, Object>> schedules(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.schedules();
    }

    public record ScheduleRequest(String weekdays, String runTime, Boolean active) {
    }

    @PutMapping("/schedules/{studentSn}")
    public Map<String, Object> schedule(HttpServletRequest request, @PathVariable long studentSn, @RequestBody(required = false) ScheduleRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.upsertSchedule(studentSn, body == null ? null : body.weekdays(), body == null ? null : body.runTime(), body == null || body.active() == null || body.active());
    }

    @GetMapping("/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.detail(sn);
    }

    public record GenerateRequest(Long studentSn, Long classSn, String from, String to) {
    }

    @PostMapping("/generate")
    public Map<String, Object> generate(HttpServletRequest request, @RequestBody GenerateRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        if (body == null || (body.studentSn() == null && body.classSn() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentSn 또는 classSn 이 필요합니다.");
        }
        LocalDate to = body.to() == null || body.to().isBlank() ? LocalDate.now() : ClassService.parseDate(body.to(), "to");
        LocalDate from = body.from() == null || body.from().isBlank() ? to.minusDays(6) : ClassService.parseDate(body.from(), "from");
        if (body.studentSn() != null) {
            return reports.generate(body.studentSn(), from, to, actor(request));
        }
        return Map.of("generated", reports.generateForClass(body.classSn(), from, to, actor(request)));
    }

    public record TextRequest(String finalText) {
    }

    @PutMapping("/{sn}/text")
    public Map<String, Object> text(HttpServletRequest request, @PathVariable long sn, @RequestBody TextRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.saveText(sn, body == null ? null : body.finalText(), actor(request));
    }

    @PostMapping("/{sn}/approve")
    public Map<String, Object> approve(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) TextRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.approve(sn, body == null ? null : body.finalText(), actor(request));
    }

    @PostMapping("/{sn}/send")
    public Map<String, Object> send(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.send(sn, actor(request));
    }

    @PostMapping("/{sn}/regenerate")
    public Map<String, Object> regenerate(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.regenerateText(sn, actor(request));
    }

    private String actor(HttpServletRequest request) {
        return api.claims(request).getSubject();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
