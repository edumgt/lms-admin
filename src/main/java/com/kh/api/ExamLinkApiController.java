package com.kh.api;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kh.auth.ExamLinkSigner;

/**
 * GET /api/exam-links?svyno=..&idx=..&userid=..&device=pc|tablet|mobile
 * Issues a signed student exam link (relative URL) for admins to hand out.
 */
@RestController
public class ExamLinkApiController {

    private static final Map<String, String> ENTRY = Map.of("pc", "examhj2", "tablet", "mexamhj2", "mobile", "mexamhj3");

    private final ExamLinkSigner signer;

    public ExamLinkApiController(ExamLinkSigner signer) {
        this.signer = signer;
    }

    @GetMapping("/api/exam-links")
    public ResponseEntity<Map<String, Object>> link(@RequestParam String svyno, @RequestParam String idx,
                                                    @RequestParam String userid,
                                                    @RequestParam(defaultValue = "pc") String device) {
        String entry = ENTRY.get(device);
        if (entry == null || userid.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", "device(pc|tablet|mobile)와 userid를 확인하세요."));
        }
        String url = "/" + entry + "?svyno=" + enc(svyno) + "&idx=" + enc(idx) + "&userid=" + enc(userid)
                + "&" + signer.sign(userid);
        return ResponseEntity.ok(Map.of("url", url));
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
