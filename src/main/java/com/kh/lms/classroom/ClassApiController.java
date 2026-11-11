package com.kh.lms.classroom;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kh.api.ApiSupport;
import com.kh.lms.LmsRows;
import com.kh.lms.role.LmsRole;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 반(lms_class) 최소 관리 — 반 배정 확정에 필요한 만큼만 (4단계 학생·반·출석부에서 확장).
 * GET /api/classes   POST /api/classes {name, levelCode?, teacherUserid?, weekdays?, startTime?, endTime?, capacity?} (OWNER)
 * PATCH /api/classes/{sn}/status {status: ACTIVE|CLOSED} (OWNER)
 */
@RestController
@RequestMapping("/api/classes")
public class ClassApiController {

    private final JdbcTemplate jdbc;
    private final ApiSupport api;

    public ClassApiController(JdbcTemplate jdbc, ApiSupport api) {
        this.jdbc = jdbc;
        this.api = api;
    }

    @GetMapping
    public List<Map<String, Object>> list(HttpServletRequest request) {
        api.requireRole(request, LmsRole.COUNSELOR, LmsRole.TEACHER);
        return LmsRows.normalize(jdbc.queryForList("SELECT c.sn, c.name, c.level_code AS levelCode, c.teacher_userid AS teacherUserid, w.name AS teacherName, c.weekdays, "
                + "c.start_time AS startTime, c.end_time AS endTime, c.capacity, c.status, c.created_at AS createdAt, "
                + "(SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL) AS members "
                + "FROM lms_class c LEFT JOIN wiz_admin w ON w.id = c.teacher_userid ORDER BY c.status, c.level_code, c.name"));
    }

    public record ClassRequest(String name, String levelCode, String teacherUserid, String weekdays, String startTime, String endTime, Integer capacity) {
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody ClassRequest b) {
        api.requireRole(request, LmsRole.OWNER);
        if (b == null || b.name() == null || b.name().isBlank() || b.name().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "반 이름은 1~50자여야 합니다.");
        }
        if (b.teacherUserid() != null && !b.teacherUserid().isBlank()
                && jdbc.queryForObject("SELECT COUNT(*) FROM wiz_admin WHERE id = ?", Integer.class, b.teacherUserid().strip()) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "강사 계정이 없습니다: " + b.teacherUserid());
        }
        if (b.capacity() != null && b.capacity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "정원은 1 이상이어야 합니다.");
        }
        jdbc.update("INSERT INTO lms_class (name, level_code, teacher_userid, weekdays, start_time, end_time, capacity, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE')",
                b.name().strip(), blank(b.levelCode()) ? null : b.levelCode().strip().toUpperCase(), blank(b.teacherUserid()) ? null : b.teacherUserid().strip(),
                blank(b.weekdays()) ? "" : b.weekdays().strip().toUpperCase(), blank(b.startTime()) ? null : b.startTime().strip(), blank(b.endTime()) ? null : b.endTime().strip(), b.capacity());
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return list(request).stream().filter(c -> ((Number) c.get("sn")).longValue() == sn).findFirst().orElseThrow();
    }

    public record StatusRequest(String status) {
    }

    @PatchMapping("/{sn}/status")
    public Map<String, Object> status(HttpServletRequest request, @PathVariable long sn, @RequestBody StatusRequest body) {
        api.requireRole(request, LmsRole.OWNER);
        String s = body == null || body.status() == null ? "" : body.status().toUpperCase();
        if (!s.equals("ACTIVE") && !s.equals("CLOSED")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 ACTIVE 또는 CLOSED 여야 합니다.");
        }
        if (jdbc.update("UPDATE lms_class SET status = ? WHERE sn = ?", s, sn) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "반이 없습니다.");
        }
        return Map.of("ok", true);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> onStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() == null ? "" : e.getReason()));
    }
}
