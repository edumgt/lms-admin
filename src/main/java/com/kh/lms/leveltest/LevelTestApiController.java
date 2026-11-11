package com.kh.lms.leveltest;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 레벨테스트 (요구사항 2-3 / HX-005 후반부). COUNSELOR 이상, 정의 등록·상태 변경은 OWNER.
 *
 * GET   /api/level-tests                      정의 목록        POST /api/level-tests {title, legacyTestcode, durationMin}
 * PATCH /api/level-tests/{sn}/status {status} ACTIVE|RETIRED   GET  /api/level-tests/sources  문항 소스(레거시 시험) 후보
 * GET   /api/level-tests/rule                 채점 규칙(활성 LEVEL_TEST_SCORING 해석값)
 * GET   /api/level-tests/stats
 * POST  /api/level-tests/issue {studentSn, intakeSn?, testSn?}   응시 링크 발급
 * GET   /api/level-tests/attempts?status=&q=&studentSn=&page=&size=
 * GET   /api/level-tests/attempts/{sn}        응시 상세(문항별 응답·정답)
 * POST  /api/level-tests/attempts/{sn}/score  채점(재채점 포함) → 진단서 DRAFT
 */
@RestController
@RequestMapping("/api/level-tests")
public class LevelTestApiController {

    private final LevelTestService levelTests;
    private final ApiSupport api;

    public LevelTestApiController(LevelTestService levelTests, ApiSupport api) {
        this.levelTests = levelTests;
        this.api = api;
    }

    @GetMapping
    public List<Map<String, Object>> tests(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.listTests();
    }

    public record TestRequest(String title, String legacyTestcode, Integer durationMin) {
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody TestRequest body) {
        api.requireRole(request, LmsRole.OWNER);
        return levelTests.createTest(body == null ? null : body.title(), body == null ? null : body.legacyTestcode(),
                body == null ? null : body.durationMin(), api.claims(request).getSubject());
    }

    public record StatusRequest(String status) {
    }

    @PatchMapping("/{sn}/status")
    public Map<String, Object> status(HttpServletRequest request, @PathVariable long sn, @RequestBody StatusRequest body) {
        api.requireRole(request, LmsRole.OWNER);
        levelTests.setTestStatus(sn, body == null ? null : body.status());
        return Map.of("ok", true);
    }

    @GetMapping("/sources")
    public List<Map<String, Object>> sources(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.sources();
    }

    @GetMapping("/rule")
    public Map<String, Object> rule(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.scoringRule();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.stats();
    }

    public record IssueRequest(Long studentSn, Long intakeSn, Long testSn) {
    }

    @PostMapping("/issue")
    public Map<String, Object> issue(HttpServletRequest request, @RequestBody IssueRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        if (body == null || body.studentSn() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "studentSn 이 필요합니다.");
        }
        return levelTests.issue(body.studentSn(), body.intakeSn(), body.testSn(), api.claims(request).getSubject());
    }

    @GetMapping("/attempts")
    public Map<String, Object> attempts(HttpServletRequest request, @RequestParam(required = false) String status,
            @RequestParam(required = false) String q, @RequestParam(required = false) Long studentSn,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.listAttempts(status, q, studentSn, page, size);
    }

    @GetMapping("/attempts/{sn}")
    public Map<String, Object> attempt(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.attemptDetail(sn);
    }

    @PostMapping("/attempts/{sn}/score")
    public Map<String, Object> score(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return levelTests.score(sn, api.claims(request).getSubject());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
