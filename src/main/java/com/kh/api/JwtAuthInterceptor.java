package com.kh.api;

import java.io.IOException;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Requires a valid "Authorization: Bearer &lt;jwt&gt;" header on /api/** (registered in WebConfig).
 * The authenticated user is exposed to controllers as the {@link #ATTR_CLAIMS} request attribute.
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_CLAIMS = "jwt.claims";

    private final JwtProvider jwtProvider;

    public JwtAuthInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true; // CORS preflight
        }

        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer ")) ? header.substring(7) : null;
        Claims claims = jwtProvider.parse(token);
        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"UNAUTHORIZED\",\"message\":\"유효한 로그인 토큰이 필요합니다.\"}");
            return false;
        }

        request.setAttribute(ATTR_CLAIMS, claims);
        return true;
    }
}
