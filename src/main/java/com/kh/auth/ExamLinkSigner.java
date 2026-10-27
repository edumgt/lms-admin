package com.kh.auth;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Signs student exam links so a student cannot take or view an exam as someone else by editing ?userid=.
 *
 *   sig = hex( HMAC-SHA256( secret, userid + "|" + exp ) ),  exp = epoch seconds
 *
 * Systems that hand out exam links (student site, SMS) append {@code &exp=..&sig=..} with the same secret.
 */
@Component
public class ExamLinkSigner {

    private final byte[] secret;
    private final long ttlSeconds;

    public ExamLinkSigner(@Value("${app.exam-link.secret}") String secret,
                          @Value("${app.exam-link.ttl-hours}") long ttlHours) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.exam-link.secret (EXAM_LINK_SECRET) must be at least 32 bytes");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (secret.startsWith("dev-only")) {
            org.slf4j.LoggerFactory.getLogger(getClass()).warn(
                    "Using the built-in development EXAM_LINK_SECRET. Set EXAM_LINK_SECRET before deploying anywhere real.");
        }
        this.ttlSeconds = ttlHours * 3600;
    }

    /** @return {@code exp=<epoch>&sig=<hex>} for the given student. */
    public String sign(String userid) {
        long exp = System.currentTimeMillis() / 1000 + ttlSeconds;
        return "exp=" + exp + "&sig=" + hmac(userid + "|" + exp);
    }

    public boolean verify(String userid, String exp, String sig) {
        if (userid == null || userid.isBlank() || exp == null || sig == null) {
            return false;
        }
        long expires;
        try {
            expires = Long.parseLong(exp);
        } catch (NumberFormatException e) {
            return false;
        }
        if (expires < System.currentTimeMillis() / 1000) {
            return false;
        }
        byte[] expected = hmac(userid + "|" + exp).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, sig.toLowerCase().getBytes(StandardCharsets.US_ASCII));
    }

    private String hmac(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }
}
