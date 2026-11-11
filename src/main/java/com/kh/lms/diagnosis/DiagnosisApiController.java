package com.kh.lms.diagnosis;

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

import jakarta.servlet.http.HttpServletRequest;

/**
 * 진단서·반 배정 (요구사항 2-3). 조회·문구 수정·재생성은 COUNSELOR 이상, 확정은 OWNER.
 * GET  /api/diagnoses?status=&q=&page=&size=     GET /api/diagnoses/stats     GET /api/diagnoses/{sn}
 * PUT  /api/diagnoses/{sn}/summary {summaryText}   POST /api/diagnoses/{sn}/regenerate   POST /api/diagnoses/{sn}/confirm {level?, classSn?}
 */
@RestController
@RequestMapping("/api/diagnoses")
public class DiagnosisApiController {

    private final DiagnosisService diagnoses;
    private final ApiSupport api;

    public DiagnosisApiController(DiagnosisService diagnoses, ApiSupport api) {
        this.diagnoses = diagnoses;
        this.api = api;
    }

    @GetMapping
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String status, @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return diagnoses.list(status, q, page, size);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return diagnoses.stats();
    }

    @GetMapping("/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return diagnoses.detail(sn);
    }

    public record SummaryRequest(String summaryText) {
    }

    @PutMapping("/{sn}/summary")
    public Map<String, Object> summary(HttpServletRequest request, @PathVariable long sn, @RequestBody SummaryRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return diagnoses.updateSummary(sn, body == null ? null : body.summaryText(), api.claims(request).getSubject());
    }

    @PostMapping("/{sn}/regenerate")
    public Map<String, Object> regenerate(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return diagnoses.regenerate(sn, api.claims(request).getSubject());
    }

    public record ConfirmRequest(String level, Long classSn) {
    }

    @PostMapping("/{sn}/confirm")
    public Map<String, Object> confirm(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) ConfirmRequest body) {
        api.requireRole(request, LmsRole.OWNER);
        return diagnoses.confirm(sn, body == null ? null : body.level(), body == null ? null : body.classSn(), api.claims(request).getSubject());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
