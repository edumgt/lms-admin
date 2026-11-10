package com.kh.lms.rule;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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
 * 룰·프롬프트·템플릿 관리 (요구사항 2-6).
 * GET  /api/rules?kind=&code=          버전 목록 (내용 길이만)
 * GET  /api/rules/{sn}                 한 버전의 전체 내용
 * GET  /api/rules/active/{code}        활성 버전
 * POST /api/rules  {kind, code, title, content, activate}   새 버전 등록 (OWNER/COUNSELOR)
 * POST /api/rules/{sn}/activate        해당 버전 활성화 (OWNER/COUNSELOR)
 */
@RestController
@RequestMapping("/api/rules")
public class RuleAssetApiController {

    private final RuleAssetService rules;
    private final ApiSupport api;

    public RuleAssetApiController(RuleAssetService rules, ApiSupport api) {
        this.rules = rules;
        this.api = api;
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpServletRequest request, @RequestParam(required = false) String kind,
            @RequestParam(required = false) String code) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return rules.list(kind, code);
    }

    @GetMapping("/{sn}")
    public Map<String, Object> get(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return rules.find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "자산이 없습니다."));
    }

    @GetMapping("/active/{code}")
    public Map<String, Object> active(HttpServletRequest request, @PathVariable String code) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return rules.active(code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "활성 버전이 없습니다: " + code));
    }

    public record AddRequest(String kind, String code, String title, String content, Boolean activate) {
    }

    @PostMapping
    public Map<String, Object> add(HttpServletRequest request, @RequestBody AddRequest body) {
        api.requireRole(request, LmsRole.COUNSELOR);
        if (body == null || isBlank(body.kind()) || isBlank(body.code()) || isBlank(body.title()) || body.content() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "kind, code, title, content 는 필수입니다.");
        }
        if (!body.code().matches("[A-Z0-9_]{3,50}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "code 는 대문자·숫자·밑줄 3~50자입니다.");
        }
        long sn = rules.addVersion(body.kind(), body.code(), body.title(), body.content(),
                body.activate() == null || body.activate(), api.claims(request).getSubject());
        return Map.of("sn", sn);
    }

    @PostMapping("/{sn}/activate")
    public Map<String, Object> activate(HttpServletRequest request, @PathVariable long sn) {
        api.requireRole(request, LmsRole.COUNSELOR);
        try {
            rules.activate(sn);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return Map.of("ok", true);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
