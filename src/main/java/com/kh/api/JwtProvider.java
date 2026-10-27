package com.kh.api;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Issues and validates the HS256 access tokens used by the /api/** endpoints.
 */
@Component
public class JwtProvider {

    public static final String CLAIM_USERTYPE = "usertype";
    public static final String CLAIM_USERNAME = "username";

    private final SecretKey key;
    private final long expirationMillis;

    public JwtProvider(@Value("${app.jwt.secret}") String secret,
                       @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be at least 32 bytes for HS256");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        if (secret.startsWith("dev-only")) {
            org.slf4j.LoggerFactory.getLogger(getClass()).warn(
                    "Using the built-in development JWT_SECRET. Set JWT_SECRET before deploying anywhere real.");
        }
        this.expirationMillis = expirationMinutes * 60_000L;
    }

    public String issue(String userid, String usertype, String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(userid)
                .claim(CLAIM_USERTYPE, usertype)
                .claim(CLAIM_USERNAME, username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(key)
                .compact();
    }

    /** @return the token's claims, or null when the token is missing, malformed, tampered with or expired. */
    public Claims parse(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public long getExpirationSeconds() {
        return expirationMillis / 1000;
    }
}
