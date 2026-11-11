package com.kh.lms.ai;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.role.LmsRole;
import com.kh.lms.role.TeacherScope;

import jakarta.servlet.http.HttpServletRequest;

/**
 * AI 파이프라인 연동 API (요구사항 2-6 처리 이력·재처리).
 *
 * GET  /api/ai/jobs?status=&type=&studentSn=&limit=   목록 (OWNER/COUNSELOR/TEACHER)
 * GET  /api/ai/jobs/stats                              상태별 건수 + 어댑터
 * GET  /api/ai/jobs/{sn}                               상세 + 처리 이력 (요청·응답 페이로드 포함)
 * POST /api/ai/jobs      {type, studentSn, refTable, refSn, input}  수동 등록 (OWNER/COUNSELOR)
 * POST /api/ai/jobs/{sn}/retry                         재처리 (OWNER/COUNSELOR)
 * POST /api/ai/callbacks/{sn}  X-Pipeline-Token        외부 파이프라인 비동기 완료 콜백 (JWT 없음)
 */
@RestController
@RequestMapping("/api/ai")
public class AiJobApiController {

    private final AiJobService service;
    private final ApiSupport api;
    private final AiPipelineProperties props;
    private final TeacherScope scope;

    public AiJobApiController(AiJobService service, ApiSupport api, AiPipelineProperties props, TeacherScope scope) {
        this.scope = scope;
        this.service = service;
        this.api = api;
        this.props = props;
    }

    @GetMapping("/jobs")
    public List<Map<String, Object>> list(HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long studentSn,
            @RequestParam(defaultValue = "50") int limit) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return com.kh.lms.LmsRows.normalize(service.list(status, type, studentSn, limit, TeacherScope.of(role, api.claims(request).getSubject())));
    }

    @GetMapping("/jobs/stats")
    public Map<String, Object> stats(HttpServletRequest request) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return service.stats(TeacherScope.of(role, api.claims(request).getSubject()));
    }

    @GetMapping("/jobs/{sn}")
    public Map<String, Object> detail(HttpServletRequest request, @PathVariable long sn) {
        LmsRole role = api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        Map<String, Object> job = service.find(sn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "작업이 없습니다."));
        // 강사는 담당 반 학생의 작업만 (학생이 없는 작업은 운영자 전용)
        scope.requireStudent(job.get("student_sn") == null ? null : ((Number) job.get("student_sn")).longValue(), TeacherScope.of(role, api.claims(request).getSubject()));
        Map<String, Object> out = com.kh.lms.LmsRows.normalize(new LinkedHashMap<>(job));
        out.put("request_payload", service.fromJson((String) job.get("request_payload")));
        out.put("response_payload", job.get("response_payload") == null ? null : service.fromJson((String) job.get("response_payload")));
        out.put("logs", com.kh.lms.LmsRows.normalize(service.logs(sn)));
        return out;
    }

    public record EnqueueRequest(String type, Long studentSn, String refTable, Long refSn, Map<String, Object> input) {
    }

    @PostMapping("/jobs")
    public Map<String, Object> enqueue(HttpServletRequest request, @RequestBody EnqueueRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        AiJobType type = body == null ? null : AiJobType.parse(body.type());
        if (type == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type 은 DIAGNOSIS, HOMEWORK, FEEDBACK, REPORT 중 하나여야 합니다.");
        }
        long sn = service.enqueue(type, body.studentSn(), body.refTable(), body.refSn(), body.input(), api.claims(request).getSubject());
        return Map.of("sn", sn, "status", "QUEUED");
    }

    @PostMapping("/jobs/{sn}/retry")
    public Map<String, Object> retry(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        try {
            service.retry(sn, api.claims(request).getSubject());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        return Map.of("sn", sn, "status", "QUEUED");
    }

    public record CallbackRequest(String status, Map<String, Object> result, String error) {
    }

    /** JWT 인터셉터에서 제외된 경로. 공유 비밀 토큰으로만 보호한다 (AI_CALLBACK_TOKEN). */
    @PostMapping("/callbacks/{sn}")
    public Map<String, Object> callback(@PathVariable long sn,
            @RequestHeader(value = "X-Pipeline-Token", required = false) String token,
            @RequestBody CallbackRequest body) {
        String expected = props.getCallbackToken();
        if (expected == null || expected.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI_CALLBACK_TOKEN 이 설정되지 않아 콜백을 받지 않습니다.");
        }
        if (token == null || !expected.equals(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid pipeline token");
        }
        try {
            service.callback(sn, body == null ? null : body.status(), body == null ? null : body.result(), body == null ? null : body.error());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        return Map.of("ok", true);
    }
}
