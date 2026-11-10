package com.kh.lms.role;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.api.JwtProvider;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 계정·권한 관리 (요구사항 2-3).
 * GET    /api/roles/me            내 역할
 * GET    /api/roles               운영 계정 목록과 실효 역할        (OWNER)
 * PUT    /api/roles/{userid}      {role: OWNER|COUNSELOR|TEACHER}  (OWNER)
 * DELETE /api/roles/{userid}      오버라이드 제거 → usertype 기본값 (OWNER)
 */
@RestController
@RequestMapping("/api/roles")
public class RoleApiController {

    private final RoleService roles;
    private final ApiSupport api;

    public RoleApiController(RoleService roles, ApiSupport api) {
        this.roles = roles;
        this.api = api;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        Claims c = api.claims(request);
        return roles.describe(c.getSubject(), c.get(JwtProvider.CLAIM_USERTYPE, String.class),
                c.get(JwtProvider.CLAIM_USERNAME, String.class));
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpServletRequest request) {
        api.requireRole(request, LmsRole.OWNER);
        return roles.listStaff();
    }

    public record GrantRequest(String role) {
    }

    @PutMapping("/{userid}")
    public Map<String, Object> grant(HttpServletRequest request, @PathVariable String userid, @RequestBody GrantRequest body) {
        api.requireRole(request, LmsRole.OWNER);
        LmsRole role = body == null ? null : LmsRole.parse(body.role());
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role 은 OWNER, COUNSELOR, TEACHER 중 하나여야 합니다.");
        }
        roles.grant(userid, role, api.claims(request).getSubject());
        return Map.of("userid", userid, "role", role.name());
    }

    @DeleteMapping("/{userid}")
    public Map<String, Object> revoke(HttpServletRequest request, @PathVariable String userid) {
        api.requireRole(request, LmsRole.OWNER);
        if (userid.equals(api.claims(request).getSubject())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "자기 자신의 역할 오버라이드는 제거할 수 없습니다.");
        }
        roles.revoke(userid);
        return Map.of("ok", true);
    }
}
