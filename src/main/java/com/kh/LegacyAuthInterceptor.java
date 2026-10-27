package com.kh;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.kh.api.JwtProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Server-side login check for the legacy (JSP) controllers, which used to rely only on a client-side
 * redirect in common/userinfo.jsp. A request passes when the session carries USERID (set by the SPA's
 * JWT -> session bridge, /api/auth/legacy-session) or when it presents a valid JWT.
 *
 * Unauthenticated page requests are redirected to /login (the SPA login, via nginx); XHR/JSON requests get 401.
 * Public paths are excluded in WebConfig. Static resources are never intercepted (not a HandlerMethod).
 */
@Component
public class LegacyAuthInterceptor implements HandlerInterceptor {

    private final JwtProvider jwtProvider;

    public LegacyAuthInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("USERID") != null) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ") && jwtProvider.parse(header.substring(7)) != null) {
            return true;
        }

        if (wantsJson(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"UNAUTHORIZED\",\"message\":\"로그인이 필요합니다.\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return false;
    }

    private static boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"))
                || (accept != null && accept.contains("application/json") && !accept.contains("text/html"))
                || request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }
}
