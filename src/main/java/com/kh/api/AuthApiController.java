package com.kh.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ultarischool.usert.UsertSvc;
import com.ultarischool.usert.usert;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * JWT login for the separate FE.
 *
 * POST /api/auth/login          -> { accessToken, tokenType, expiresIn, user }   (public)
 * GET  /api/auth/me             -> current user from the token
 * POST /api/auth/legacy-session -> opens an HttpSession for screens not yet migrated from JSP
 * POST /api/auth/logout         -> closes that legacy session (the JWT itself is dropped by the FE)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UsertSvc usertSvc;
    private final JwtProvider jwtProvider;
    private final ApiSupport api;

    public AuthApiController(UsertSvc usertSvc, JwtProvider jwtProvider, ApiSupport api) {
        this.usertSvc = usertSvc;
        this.jwtProvider = jwtProvider;
        this.api = api;
    }

    public record LoginRequest(String userid, String userpw) {
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        if (req == null || isBlank(req.userid()) || isBlank(req.userpw())) {
            return error(HttpStatus.BAD_REQUEST, "아이디와 비밀번호를 입력하세요.");
        }

        usert cond = new usert();
        cond.setUserid(req.userid().trim());
        cond.setUserpw(req.userpw());
        usert user = usertSvc.selectLoginHtt(cond);
        if (user == null) {
            return error(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accessToken", jwtProvider.issue(user.getUserid(), user.getUsertypecode(), user.getUsername()));
        body.put("tokenType", "Bearer");
        body.put("expiresIn", jwtProvider.getExpirationSeconds());
        body.put("user", userOf(user.getUserid(), user.getUsertypecode(), user.getUsername()));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        Claims c = api.claims(request);
        return userOf(c.getSubject(), c.get(JwtProvider.CLAIM_USERTYPE, String.class),
                c.get(JwtProvider.CLAIM_USERNAME, String.class));
    }

    /** Bridge for the strangler migration: legacy JSP controllers still read USERID/USERTYPE from the session. */
    @PostMapping("/legacy-session")
    public Map<String, Object> legacySession(HttpServletRequest request) {
        Claims c = api.claims(request);
        HttpSession session = request.getSession(true);
        session.setAttribute("USERID", c.getSubject());
        session.setAttribute("USERTYPE", c.get(JwtProvider.CLAIM_USERTYPE, String.class));
        return Map.of("ok", true);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Map.of("ok", true);
    }

    private static Map<String, Object> userOf(String userid, String usertype, String username) {
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("userid", userid);
        user.put("usertype", usertype);
        user.put("username", username);
        return user;
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", status.name(), "message", message));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
