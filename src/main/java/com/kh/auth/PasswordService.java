package com.kh.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Admin (wiz_admin) password hashing.
 * New hashes are BCrypt. Legacy unsalted MD5 hashes are still accepted so existing accounts keep working,
 * and callers re-hash them with BCrypt on the next successful login ({@link #needsUpgrade}).
 */
@Service
public class PasswordService {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(10);

    public String hash(String raw) {
        return bcrypt.encode(raw);
    }

    public boolean matches(String raw, String stored) {
        if (raw == null || stored == null || stored.isEmpty()) {
            return false;
        }
        if (isBcrypt(stored)) {
            return bcrypt.matches(raw, stored);
        }
        // Legacy: MySQL md5() hex digest
        byte[] expected = md5Hex(raw).getBytes(StandardCharsets.US_ASCII);
        byte[] actual = stored.toLowerCase().getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }

    public boolean needsUpgrade(String stored) {
        return stored != null && !isBcrypt(stored);
    }

    private static boolean isBcrypt(String stored) {
        return stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$");
    }

    private static String md5Hex(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
