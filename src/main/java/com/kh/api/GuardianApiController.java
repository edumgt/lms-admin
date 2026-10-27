package com.kh.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ultarischool.etcgo.EtcgoSvc;
import com.ultarischool.etcgo.etcgo;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 보호자 관리 CRUD (replaces etcgoForm / etcgoRead / etcgoSave / etcgoDelete).
 *
 * GET    /api/guardians/{sn}
 * POST   /api/guardians          { elsname, phone, zipcode, elsjiaddr, elsroaddr }
 * PUT    /api/guardians/{sn}     { elsname, zipcode, elsjiaddr, elsroaddr }   (phone links students; not editable)
 * DELETE /api/guardians/{sn}     refused while students are linked, and for sn 1 (B2C)
 */
@RestController
@RequestMapping("/api/guardians")
public class GuardianApiController {

    private static final String PERMISSION = "etcgo/list";
    private static final int B2C_GUARDIAN_SN = 1;

    private final EtcgoSvc etcgoSvc;
    private final ApiSupport api;

    public GuardianApiController(EtcgoSvc etcgoSvc, ApiSupport api) {
        this.etcgoSvc = etcgoSvc;
        this.api = api;
    }

    public record GuardianRequest(String elsname, String phone, String zipcode, String elsjiaddr, String elsroaddr) {
    }

    @GetMapping("/{sn}")
    public ResponseEntity<Map<String, Object>> get(HttpServletRequest request, @PathVariable int sn) {
        api.requirePermission(request, PERMISSION);
        etcgo g = etcgoSvc.selectByPrimaryKey(sn);
        return g == null ? notFound() : ResponseEntity.ok(toBody(g));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(HttpServletRequest request, @RequestBody GuardianRequest body) {
        api.requirePermission(request, PERMISSION);
        String error = validate(body, true);
        if (error != null) {
            return badRequest(error);
        }
        etcgo g = new etcgo();
        apply(g, body);
        g.setPhone(body.phone().trim());
        etcgoSvc.insert(g);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @PutMapping("/{sn}")
    public ResponseEntity<Map<String, Object>> update(HttpServletRequest request, @PathVariable int sn,
                                                      @RequestBody GuardianRequest body) {
        api.requirePermission(request, PERMISSION);
        etcgo g = etcgoSvc.selectByPrimaryKey(sn);
        if (g == null) {
            return notFound();
        }
        String error = validate(body, false);
        if (error != null) {
            return badRequest(error);
        }
        apply(g, body);
        etcgoSvc.updateByPrimaryKey(g);
        return ResponseEntity.ok(toBody(etcgoSvc.selectByPrimaryKey(sn)));
    }

    @DeleteMapping("/{sn}")
    public ResponseEntity<Map<String, Object>> delete(HttpServletRequest request, @PathVariable int sn) {
        api.requirePermission(request, PERMISSION);
        etcgo g = etcgoSvc.selectByPrimaryKey(sn);
        if (g == null) {
            return notFound();
        }
        if (sn == B2C_GUARDIAN_SN) {
            return conflict("1번 B2C 전용 단체 정보는 삭제할 수 없습니다.");
        }
        if (ApiSupport.toLong(g.getGocnt()) > 0) {
            return conflict("소속 회원이 있어 삭제할 수 없습니다.");
        }
        etcgoSvc.deleteByPrimaryKey(sn);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private static String validate(GuardianRequest b, boolean creating) {
        if (b == null || b.elsname() == null || b.elsname().isBlank()) {
            return "보호자 명을 입력하세요.";
        }
        if (creating && (b.phone() == null || !b.phone().replaceAll("[^0-9]", "").matches("\\d{9,11}"))) {
            return "연락처를 숫자 9~11자리로 입력하세요.";
        }
        return null;
    }

    private static void apply(etcgo g, GuardianRequest b) {
        g.setElsname(b.elsname().trim());
        g.setZipcode(nz(b.zipcode()));
        g.setElsjiaddr(nz(b.elsjiaddr()));
        g.setElsroaddr(nz(b.elsroaddr()));
    }

    private static Map<String, Object> toBody(etcgo g) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sn", g.getSn());
        m.put("elsname", g.getElsname());
        m.put("phone", g.getPhone());
        m.put("zipcode", g.getZipcode());
        m.put("elsjiaddr", g.getElsjiaddr());
        m.put("elsroaddr", g.getElsroaddr());
        m.put("studentCount", ApiSupport.toLong(g.getGocnt()));
        m.put("deletable", g.getSn() != null && g.getSn() != B2C_GUARDIAN_SN && ApiSupport.toLong(g.getGocnt()) == 0);
        return m;
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    private static ResponseEntity<Map<String, Object>> notFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "NOT_FOUND", "message", "보호자를 찾을 수 없습니다."));
    }

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", "BAD_REQUEST", "message", message));
    }

    private static ResponseEntity<Map<String, Object>> conflict(String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "CONFLICT", "message", message));
    }
}
