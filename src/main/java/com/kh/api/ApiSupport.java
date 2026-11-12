package com.kh.api;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.kh.lms.role.LmsRole;
import com.kh.lms.role.RoleService;
import com.khsmart.kr.Member1Svc;

import edumgt.common.util.PageVO;
import edumgt.common.util.SearchVO;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Shared helpers for the REST controllers: current user, menu permission check and paging envelope.
 */
@Component
public class ApiSupport {

    private final Member1Svc member1Svc;
    private final RoleService roleService;

    public ApiSupport(Member1Svc member1Svc, RoleService roleService) {
        this.member1Svc = member1Svc;
        this.roleService = roleService;
    }

    /** LMS 역할 (대표/상담실장/강사). lms_staff_role 오버라이드 → usertype 매핑 순. 없으면 null. */
    public LmsRole role(HttpServletRequest request) {
        Claims c = claims(request);
        return roleService.resolve(c.getSubject(), c.get(JwtProvider.CLAIM_USERTYPE, String.class));
    }

    /** 나열한 역할 중 하나가 아니면 403. OWNER 는 항상 통과한다. */
    public LmsRole requireRole(HttpServletRequest request, LmsRole... allowed) {
        LmsRole role = role(request);
        if (role == LmsRole.OWNER) {
            return role;
        }
        for (LmsRole a : allowed) {
            if (a == role) {
                return role;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이 기능에 대한 역할 권한이 없습니다.");
    }

    public Claims claims(HttpServletRequest request) {
        return (Claims) request.getAttribute(JwtAuthInterceptor.ATTR_CLAIMS);
    }

    public String usertype(HttpServletRequest request) {
        return claims(request).get(JwtProvider.CLAIM_USERTYPE, String.class);
    }

    /**
     * Same rule the JSP controllers apply (tuserpermi usertype + progname), so a role sees the
     * same screens in the SPA as it did in the legacy UI.
     */
    public void requirePermission(HttpServletRequest request, String progname) {
        SearchVO searchVO = new SearchVO();
        searchVO.setUsertype(usertype(request));
        searchVO.setProgname(progname);
        String granted = member1Svc.selectMemberPermiOne(searchVO);
        if (granted == null || granted.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이 메뉴에 대한 권한이 없습니다.");
        }
    }

    /** Numeric DB values arrive as strings in the legacy VOs; null/blank/garbage become 0. */
    public static long toLong(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return new BigDecimal(value.trim()).longValue();
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    /** Page size requested by the FE (it fits rows to the screen height), clamped to a sane range. */
    public static int pageSize(int requested) {
        return Math.max(1, Math.min(requested, 100));
    }

    public Map<String, Object> page(PageVO paging, List<?> items) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", paging.getPage());
        body.put("size", paging.getDisplayRowCount());
        body.put("totalPages", paging.getTotPage());
        body.put("totalItems", paging.getTotRow());
        body.put("items", items);
        return body;
    }
}
