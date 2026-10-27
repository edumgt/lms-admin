package com.kh.auth;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Identity check for the public student exam flow (/examhj, /teststart, /edmsaveexam, ...), which used to
 * trust ?userid= blindly.
 *
 * A request is verified when
 *  - an admin is logged in (exam preview from 시험지 관리), or
 *  - it carries a valid signed link (?userid=..&exp=..&sig=.., see {@link ExamLinkSigner}); the student id is
 *    then remembered in the session, so the in-exam links and form posts need no signature, or
 *  - the session already verified this same userid.
 * Asking for a different userid than the verified one is never allowed.
 *
 * app.exam-link.mode: "warn" (default) logs unverified access and lets it through, so links issued by external
 * systems keep working until they sign them; "enforce" rejects it with 403.
 */
@Component
public class ExamAccessInterceptor implements HandlerInterceptor {

    static final String VERIFIED_STUDENT = "EXAM_VERIFIED_USERID";
    private static final Logger log = LoggerFactory.getLogger(ExamAccessInterceptor.class);

    private final ExamLinkSigner signer;
    private final boolean enforce;

    public ExamAccessInterceptor(ExamLinkSigner signer, @Value("${app.exam-link.mode}") String mode) {
        this.signer = signer;
        this.enforce = "enforce".equalsIgnoreCase(mode);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HttpSession existing = request.getSession(false);
        if (existing != null && existing.getAttribute("USERID") != null) {
            return true; // admin preview
        }

        String userid = request.getParameter("userid");
        if (userid == null || userid.isBlank()) {
            // /edmsaveexam from the exam page posts the student id stored at /teststart
            userid = existing != null ? (String) existing.getAttribute("EXAMUSERID") : null;
        }
        String verified = existing != null ? (String) existing.getAttribute(VERIFIED_STUDENT) : null;

        if (userid != null && !userid.isBlank()) {
            if (userid.equals(verified)) {
                return true;
            }
            if (verified != null) {
                return reject(request, response, "verified as another student");
            }
            if (signer.verify(userid, request.getParameter("exp"), request.getParameter("sig"))) {
                request.getSession(true).setAttribute(VERIFIED_STUDENT, userid);
                return true;
            }
        }
        return enforce ? reject(request, response, "unsigned link") : warn(request);
    }

    private boolean warn(HttpServletRequest request) {
        log.warn("Unverified student exam access: {} userid={} (set EXAM_LINK_MODE=enforce to block)",
                request.getRequestURI(), request.getParameter("userid"));
        return true;
    }

    private boolean reject(HttpServletRequest request, HttpServletResponse response, String reason) throws IOException {
        log.warn("Rejected student exam access ({}): {} userid={}", reason, request.getRequestURI(),
                request.getParameter("userid"));
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write("<!doctype html><meta charset=\"utf-8\"><title>접근 불가</title>"
                + "<p style=\"font-family:sans-serif;padding:24px\">유효하지 않거나 만료된 시험 링크입니다. "
                + "학원에서 받은 시험 링크로 다시 접속해 주세요.</p>");
        return false;
    }
}
