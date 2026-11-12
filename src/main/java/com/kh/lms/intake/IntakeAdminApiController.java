package com.kh.lms.intake;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.leveltest.LevelTestService;
import com.kh.lms.role.LmsRole;
import com.kh.lms.role.RoleService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 접수 관리 API (요구사항 2-3, HX-005 전반부). 상담실장(COUNSELOR) 이상. 강사(TEACHER)는 403.
 *
 * GET   /api/intakes?status=&kind=&q=&from=&to=&page=&size=   목록 (페이지 봉투 {items,page,size,totalPages,totalItems})
 * GET   /api/intakes/stats                                     상태별 건수·오늘 접수·24시간 경과 대기
 * GET   /api/intakes/assignees                                 담당 배정 후보 (OWNER/COUNSELOR 역할 계정)
 * GET   /api/intakes/{sn}                                      상세 + 이력 + 전환된 학생
 * PATCH /api/intakes/{sn}/status  {status, note?, reservedAt?, assignedTo?}
 * PATCH /api/intakes/{sn}/assign  {assignedTo}                 담당만 변경
 * PUT   /api/intakes/{sn}         {studentSchool?, studentGrade?, guardianName?, message?, preferredAt?, preferredAt2?}
 * POST  /api/intakes/{sn}/convert                              보호자(전화 재사용)+학생 생성, student_sn 연결
 * POST  /api/intakes/{sn}/level-test {testSn?}                 전환된 학생에게 레벨테스트 링크 발급 (lms-student 응시 URL)
 */
@RestController
@RequestMapping("/api/intakes")
public class IntakeAdminApiController {

    private static final Set<String> ASSIGNABLE = Set.of(LmsRole.OWNER.name(), LmsRole.COUNSELOR.name());

    private final IntakeService intakes;
    private final RoleService roles;
    private final LevelTestService levelTests;
    private final ApiSupport api;

    public IntakeAdminApiController(IntakeService intakes, RoleService roles, LevelTestService levelTests, ApiSupport api) {
        this.intakes = intakes;
        this.roles = roles;
        this.levelTests = levelTests;
        this.api = api;
    }

    @GetMapping
    public Map<String, Object> list(HttpServletRequest request,
            @RequestParam(required = false) String status, @RequestParam(required = false) String kind,
            @RequestParam(required = false) String q, @RequestParam(required = false) String from,
            @RequestParam(required = false) String to, @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.list(status, kind, q, from, to, page, size);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.stats();
    }

    @GetMapping("/calendar")
    public List<Map<String, Object>> calendar(HttpServletRequest request, @RequestParam String from, @RequestParam String to) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.consultationCalendar(from, to);
    }

    @GetMapping("/alerts")
    public Map<String, Object> alerts(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.consultationAlerts();
    }

    @GetMapping("/assignees")
    public List<Map<String, Object>> assignees(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return roles.listStaff().stream()
                .filter(r -> r.get("role") != null && ASSIGNABLE.contains(String.valueOf(r.get("role"))))
                .map(r -> Map.<String, Object>of("userid", r.get("userid"), "username", r.get("username") == null ? "" : r.get("username"), "role", r.get("role")))
                .collect(Collectors.toList());
    }

    /** 전화·방문 접수 직접 등록. {kind?, source: PHONE|VISIT, studentName, guardianPhone, guardianName?, studentSchool?, studentGrade?, preferredAt?, message?} */
    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.createByStaff(body == null ? Map.of() : body, actor(request));
    }

    @GetMapping("/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.detail(sn);
    }

    public record StatusRequest(String status, String note, String reservedAt, String assignedTo) {
    }

    @PatchMapping("/{sn}/status")
    public Map<String, Object> changeStatus(HttpServletRequest request, @PathVariable long sn, @RequestBody StatusRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.changeStatus(sn, body == null ? null : body.status(), body == null ? null : body.note(),
                body == null ? null : body.reservedAt(), body == null ? null : body.assignedTo(), actor(request));
    }

    public record AssignRequest(String assignedTo) {
    }

    @PatchMapping("/{sn}/assign")
    public Map<String, Object> assign(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) AssignRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.assign(sn, body == null ? null : body.assignedTo(), actor(request));
    }

    @PutMapping("/{sn}")
    public Map<String, Object> update(HttpServletRequest request, @PathVariable long sn, @RequestBody Map<String, Object> body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.update(sn, body == null ? Map.of() : body, actor(request));
    }

    @PostMapping("/{sn}/convert")
    public Map<String, Object> convert(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        return intakes.convert(sn, actor(request));
    }

    public record LevelTestRequest(Long testSn) {
    }

    @PostMapping("/{sn}/level-test")
    public Map<String, Object> issueLevelTest(HttpServletRequest request, @PathVariable long sn, @RequestBody(required = false) LevelTestRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        Map<String, Object> intake = intakes.find(sn).orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "접수 건이 없습니다."));
        if (intake.get("studentSn") == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "먼저 '학생으로 전환' 을 해야 레벨테스트 링크를 발급할 수 있습니다.");
        }
        return levelTests.issue(((Number) intake.get("studentSn")).longValue(), sn, body == null ? null : body.testSn(), actor(request));
    }

    private String actor(HttpServletRequest request) {
        return api.claims(request).getSubject();
    }

    /** 4xx 사유를 본문 message 로 내려 FE(api.js ApiError) 가 그대로 보여 주게 한다. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
