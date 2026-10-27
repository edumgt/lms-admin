package com.kh.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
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

import com.kh.auth.PasswordService;
import com.ultarischool.usercode.UsercodeSvc;
import com.ultarischool.usert.UsertSvc;
import com.ultarischool.usert.UsertVO;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 관리자 관리 (wiz_admin) - replaces staffRead / staffForm / usertSave / staffDelete.
 * The legacy update wrote to the wrong table (usert) and the detail page printed the password hash into
 * the HTML; this API never returns the hash and only re-hashes (BCrypt) when a new password is given.
 * Changes are limited to super admins (SA): an admin account controls every screen's permission.
 *
 * GET    /api/staff/options        roles for the select box
 * GET    /api/staff/{userid}
 * POST   /api/staff                { userid, username, usertypecode, mobile, password }
 * PUT    /api/staff/{userid}       { username, usertypecode, mobile, password? }
 * DELETE /api/staff/{userid}
 */
@RestController
@RequestMapping("/api/staff")
public class StaffApiController {

    private final SqlSessionTemplate sql;
    private final UsertSvc usertSvc;
    private final UsercodeSvc usercodeSvc;
    private final PasswordService passwords;
    private final ApiSupport api;

    public StaffApiController(SqlSessionTemplate sql, UsertSvc usertSvc, UsercodeSvc usercodeSvc,
                              PasswordService passwords, ApiSupport api) {
        this.sql = sql;
        this.usertSvc = usertSvc;
        this.usercodeSvc = usercodeSvc;
        this.passwords = passwords;
        this.api = api;
    }

    public record StaffRequest(String userid, String username, String usertypecode, String mobile, String password) {
    }

    @GetMapping("/options")
    public Map<String, Object> options() {
        List<Map<String, String>> roles = usercodeSvc.selUserAdmin().stream()
                .map(c -> Map.of("value", c.getCode(), "label", c.getCodename()))
                .toList();
        return Map.of("roles", roles);
    }

    @GetMapping("/{userid}")
    public ResponseEntity<Object> get(@PathVariable String userid) {
        Map<String, Object> row = sql.selectOne("selectAdminForApi", userid);
        return row == null ? error(HttpStatus.NOT_FOUND, "관리자를 찾을 수 없습니다.") : ResponseEntity.ok(row);
    }

    @PostMapping
    public ResponseEntity<Object> create(HttpServletRequest request, @RequestBody StaffRequest body) {
        ResponseEntity<Object> denied = requireSuperAdmin(request);
        if (denied != null) {
            return denied;
        }
        String invalid = validate(body, true);
        if (invalid != null) {
            return error(HttpStatus.BAD_REQUEST, invalid);
        }
        if (sql.selectOne("selectAdminForApi", body.userid().trim()) != null) {
            return error(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        UsertVO vo = new UsertVO();
        vo.setId(body.userid().trim());
        vo.setName(body.username().trim());
        vo.setPermi(body.usertypecode());
        vo.setHphone(nz(body.mobile()));
        vo.setPasswd(body.password()); // hashed with BCrypt in UsertSvc.insertStaff
        usertSvc.insertStaff(vo);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @PutMapping("/{userid}")
    public ResponseEntity<Object> update(HttpServletRequest request, @PathVariable String userid,
                                         @RequestBody StaffRequest body) {
        ResponseEntity<Object> denied = requireSuperAdmin(request);
        if (denied != null) {
            return denied;
        }
        if (sql.selectOne("selectAdminForApi", userid) == null) {
            return error(HttpStatus.NOT_FOUND, "관리자를 찾을 수 없습니다.");
        }
        String invalid = validate(body, false);
        if (invalid != null) {
            return error(HttpStatus.BAD_REQUEST, invalid);
        }
        Map<String, Object> p = new HashMap<>();
        p.put("userid", userid);
        p.put("username", body.username().trim());
        p.put("usertypecode", body.usertypecode());
        p.put("mobile", nz(body.mobile()));
        sql.update("updateAdminInfo", p);
        if (body.password() != null && !body.password().isBlank()) {
            sql.update("updateAdminPasswd", Map.of("id", userid, "passwd", passwords.hash(body.password())));
        }
        return ResponseEntity.ok(sql.selectOne("selectAdminForApi", userid));
    }

    @DeleteMapping("/{userid}")
    public ResponseEntity<Object> delete(HttpServletRequest request, @PathVariable String userid) {
        ResponseEntity<Object> denied = requireSuperAdmin(request);
        if (denied != null) {
            return denied;
        }
        if (userid.equals(api.claims(request).getSubject())) {
            return error(HttpStatus.CONFLICT, "로그인한 본인 계정은 삭제할 수 없습니다.");
        }
        if (sql.delete("deleteAdminById", userid) == 0) {
            return error(HttpStatus.NOT_FOUND, "관리자를 찾을 수 없습니다.");
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private ResponseEntity<Object> requireSuperAdmin(HttpServletRequest request) {
        return "SA".equals(api.usertype(request)) ? null
                : error(HttpStatus.FORBIDDEN, "관리자 계정 변경은 슈퍼관리자(SA)만 할 수 있습니다.");
    }

    private static String validate(StaffRequest b, boolean creating) {
        if (b == null || b.username() == null || b.username().isBlank()) {
            return "이름을 입력하세요.";
        }
        if (b.usertypecode() == null || b.usertypecode().isBlank()) {
            return "분류(권한)를 선택하세요.";
        }
        if (creating && (b.userid() == null || !b.userid().trim().matches("[A-Za-z0-9._@-]{3,50}"))) {
            return "아이디는 영문/숫자/._@- 3~50자로 입력하세요.";
        }
        if ((creating || (b.password() != null && !b.password().isBlank()))
                && (b.password() == null || b.password().length() < 8)) {
            return "비밀번호는 8자 이상이어야 합니다.";
        }
        return null;
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    private static ResponseEntity<Object> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", status.name(), "message", message));
    }
}
