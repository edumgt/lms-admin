package com.kh.lms.role;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoleService {

    private final JdbcTemplate jdbc;

    public RoleService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** lms_staff_role 우선, 없으면 usertype 매핑. 둘 다 없으면 null (LMS 운영 권한 없음). */
    public LmsRole resolve(String userid, String usertype) {
        LmsRole override = override(userid);
        return override != null ? override : LmsRole.fromUsertype(usertype);
    }

    public LmsRole override(String userid) {
        if (userid == null) {
            return null;
        }
        try {
            List<String> rows = jdbc.queryForList("SELECT role FROM lms_staff_role WHERE userid = ?", String.class, userid);
            return rows.isEmpty() ? null : LmsRole.parse(rows.get(0));
        } catch (DataAccessException e) {
            return null; // 스키마 미적용 상태: usertype 매핑으로만 동작
        }
    }

    /** 운영 계정 전체와 실효 역할. wiz_admin 이 레거시 계정 테이블이다. */
    public List<Map<String, Object>> listStaff() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT a.id AS userid, a.name AS username, a.permi AS usertype, r.role AS overrideRole, r.granted_by AS grantedBy, r.granted_at AS grantedAt "
                        + "FROM wiz_admin a LEFT JOIN lms_staff_role r ON r.userid = a.id ORDER BY a.id");
        for (Map<String, Object> row : rows) {
            LmsRole override = LmsRole.parse((String) row.get("overrideRole"));
            LmsRole effective = override != null ? override : LmsRole.fromUsertype((String) row.get("usertype"));
            row.put("role", effective == null ? null : effective.name());
        }
        return rows;
    }

    public void grant(String userid, LmsRole role, String grantedBy) {
        jdbc.update("INSERT INTO lms_staff_role (userid, role, granted_by) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE role = VALUES(role), granted_by = VALUES(granted_by), granted_at = CURRENT_TIMESTAMP",
                userid, role.name(), grantedBy);
    }

    public void revoke(String userid) {
        jdbc.update("DELETE FROM lms_staff_role WHERE userid = ?", userid);
    }

    public Map<String, Object> describe(String userid, String usertype, String username) {
        Map<String, Object> m = new LinkedHashMap<>();
        LmsRole role = resolve(userid, usertype);
        m.put("userid", userid);
        m.put("username", username);
        m.put("usertype", usertype);
        m.put("role", role == null ? null : role.name());
        return m;
    }
}
