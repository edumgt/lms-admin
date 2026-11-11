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
import com.kh.lms.role.TeacherScope;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 학부모 리포트 (요구사항 2-5). 조회 TEACHER 포함(담당 반 학생만 — {@link TeacherScope}), 생성·승인·발송은 COUNSELOR 이상.
 * GET  /api/reports?status=&q=&studentSn=&page=&size=   GET /api/reports/stats   GET /api/reports/{sn}
 * POST /api/reports/generate {studentSn | classSn, from, to}   GET /api/reports/preview?studentSn=&from=&to= (집계만)
 * PUT  /api/reports/{sn}/text {finalText}   POST /api/reports/{sn}/approve {finalText?}   POST /api/reports/{sn}/send   POST /api/reports/{sn}/regenerate
 * GET  /api/reports/{sn}/pdf  방사형 차트 중심 A4 요약 PDF (기간이 한 달 전체면 월간 요약 양식)   POST /generate 에 {month:"YYYY-MM"} 를 주면 월간 리포트
 * GET  /api/public/reports/{token}/pdf  알림톡 첨부 링크 (JWT 없음, 발송된 리포트의 열람 토큰)
 * GET  /api/reports/schedules   PUT /api/reports/schedules/{studentSn} {weekdays, runTime, active}
 */
@RestController
@RequestMapping("/api")
public class ReportApiController {

    private final ReportService reports;
    private final ApiSupport api;
    private final TeacherScope scope;

    public ReportApiController(ReportService reports, ApiSupport api, TeacherScope scope) {
        this.reports = reports;
        this.api = api;
        this.scope = scope;
    }

    /** 강사면 userid(담당 반으로 범위 제한), 아니면 null. */
    private String teacher(HttpServletRequest request, LmsRole role) {
        return TeacherScope.of(role, actor(request));
    }

    @GetMapping("/reports")
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(required = false) String q,
            @RequestParam(required = false) Long studentSn, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.list(status, q, studentSn, page, size, teacher(request, role));
    }

    @GetMapping("/reports/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return reports.stats(teacher(request, role));
    }

    @GetMapping("/reports/preview")
    public Map<String, Object> preview(HttpServletRequest request, @RequestParam long studentSn, @RequestParam String from, @RequestParam String to) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        scope.requireStudent(studentSn, teacher(request, role));
        return reports.buildMetrics(studentSn, ClassService.parseDate(from, "from"), ClassService.parseDate(to, "to"));
    }

    @GetMapping("/reports/schedules")
    public List<Map<String, Object>> schedules(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.schedules();
    }

    public record ScheduleRequest(String weekdays, String runTime, Boolean active) {
    }

    @PutMapping("/reports/schedules/{studentSn}")
    public Map<String, Object> schedule(HttpServletRequest request, @PathVariable long studentSn, @RequestBody(required = false) ScheduleRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.upsertSchedule(studentSn, body == null ? null : body.weekdays(), body == null ? null : body.runTime(), body == null || body.active() == null || body.active());
    }

    @GetMapping("/reports/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> r = reports.detail(sn);
        scope.requireStudent(((Number) r.get("studentSn")).longValue(), teacher(request, role));
        return r;
    }

    public record GenerateRequest(Long studentSn, Long classSn, String from, String to, String month) {
    }

    @PostMapping("/reports/generate")
    public Map<String, Object> generate(HttpServletRequest request, @RequestBody GenerateRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        if (body == null || (body.studentSn() == null && body.classSn() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentSn 또는 classSn 이 필요합니다.");
        }
        LocalDate to;
        LocalDate from;
        if (body.month() != null && !body.month().isBlank()) {
            // 월간 요약: 그 달 1일 ~ 말일
            try {
                from = java.time.YearMonth.parse(body.month().strip()).atDay(1);
            } catch (java.time.format.DateTimeParseException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "month 는 YYYY-MM 형식이어야 합니다.");
            }
            to = from.withDayOfMonth(from.lengthOfMonth());
        } else {
            to = body.to() == null || body.to().isBlank() ? LocalDate.now() : ClassService.parseDate(body.to(), "to");
            from = body.from() == null || body.from().isBlank() ? to.minusDays(6) : ClassService.parseDate(body.from(), "from");
        }
        if (body.studentSn() != null) {
            return reports.generate(body.studentSn(), from, to, actor(request));
        }
        return Map.of("generated", reports.generateForClass(body.classSn(), from, to, actor(request)));
    }

    @GetMapping("/reports/{sn}/pdf")
    public ResponseEntity<byte[]> pdf(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> r = reports.detail(sn);
        scope.requireStudent(((Number) r.get("studentSn")).longValue(), teacher(request, role));
        return pdfResponse(reports.pdf(sn), "report-" + sn + ".pdf");
    }

    /** JWT 인터셉터 제외 경로 (WebConfig). 추측할 수 없는 32자 열람 토큰으로만 보호한다. */
    @GetMapping("/public/reports/{token}/pdf")
    public ResponseEntity<byte[]> publicPdf(@PathVariable String token) {
        return pdfResponse(reports.publicPdf(token), "report.pdf");
    }

    private static ResponseEntity<byte[]> pdfResponse(byte[] body, String filename) {
        return ResponseEntity.ok().contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "inline; filename=\"" + filename + "\"").header("Cache-Control", "private, no-store").body(body);
    }

    public record TextRequest(String finalText) {
    }

    @PutMapping("/reports/{sn}/text")
    public Map<String, Object> text(HttpServletRequest request, @PathVariable long sn, @RequestBody TextRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.saveText(sn, body == null ? null : body.finalText(), actor(request));
    }

    @PostMapping("/reports/{sn}/approve")
    public Map<String, Object> approve(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) TextRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.approve(sn, body == null ? null : body.finalText(), actor(request));
    }

    @PostMapping("/reports/{sn}/send")
    public Map<String, Object> send(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return reports.send(sn, actor(request));
    }

    @PostMapping("/reports/{sn}/regenerate")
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
