package com.kh.lms.student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kh.lms.LmsRows;
import com.kh.lms.role.TeacherScope;

/**
 * LMS 학생(lms_student)·보호자(lms_guardian) 관리 (요구사항 2-3, 4단계).
 * 학생은 접수 전환(IntakeService.convert) 또는 여기서 수동 등록(전화·방문)으로 생긴다. 레거시 학습 계정(usert.userid) 은 선택적으로 연결한다.
 */
@Service
public class LmsStudentService {

    private static final Logger log = LoggerFactory.getLogger(LmsStudentService.class);
    public static final List<String> STATUSES = List.of("PROSPECT", "TESTED", "ENROLLED", "LEAVE", "WITHDRAWN");
    private static final String COLUMNS = "s.sn, s.userid, s.name, s.school, s.grade, s.phone, s.guardian_sn AS guardianSn, s.status, s.level_code AS levelCode, s.class_sn AS classSn, "
            + "s.enrolled_at AS enrolledAt, s.memo, s.created_at AS createdAt, s.updated_at AS updatedAt, g.name AS guardianName, g.phone AS guardianPhone, g.relation AS guardianRelation, "
            + "g.alimtalk_optin AS alimtalkOptin, c.name AS className, c.level_code AS classLevel, m.id AS onlineId, m.name AS accountName, "
            + "(SELECT a.status FROM lms_test_attempt a WHERE a.student_sn = s.sn ORDER BY a.sn DESC LIMIT 1) AS lastAttemptStatus, "
            + "(SELECT d.status FROM lms_diagnosis d WHERE d.student_sn = s.sn ORDER BY d.sn DESC LIMIT 1) AS lastDiagnosisStatus";
    private static final String FROM = " FROM lms_student s LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn LEFT JOIN lms_class c ON c.sn = s.class_sn LEFT JOIN wiz_member m ON m.id = s.userid";

    private final JdbcTemplate jdbc;

    public LmsStudentService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** @param teacher 강사 userid 면 담당 반 학생만, null 이면 전체 */
    public Map<String, Object> list(String status, String levelCode, Long classSn, String q, int page, int size, String teacher) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacher != null) {
            where.append(" AND ").append(TeacherScope.STUDENT);
            args.add(teacher);
        }
        if (notBlank(status)) {
            where.append(" AND s.status = ?");
            args.add(status.toUpperCase());
        }
        if (notBlank(levelCode)) {
            where.append(" AND s.level_code = ?");
            args.add(levelCode.toUpperCase());
        }
        if (classSn != null) {
            where.append(classSn == 0 ? " AND s.class_sn IS NULL" : " AND s.class_sn = ?");
            if (classSn != 0) {
                args.add(classSn);
            }
        }
        if (notBlank(q)) {
            where.append(" AND (s.name LIKE ? OR g.phone LIKE ? OR s.phone LIKE ? OR s.school LIKE ? OR s.userid LIKE ?)");
            String like = "%" + q.strip() + "%";
            for (int i = 0; i < 5; i++) {
                args.add(like);
            }
        }
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(1, page);
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + FROM + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = LmsRows.normalize(jdbc.queryForList("SELECT " + COLUMNS + FROM + where + " ORDER BY s.created_at DESC, s.sn DESC LIMIT ? OFFSET ?", args.toArray()));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    /** @param teacher 강사 userid 면 담당 반 학생만 집계, null 이면 전체 */
    public Map<String, Object> stats(String teacher) {
        String scope = teacher == null ? "1=1" : TeacherScope.STUDENT;
        Object[] args = teacher == null ? new Object[0] : new Object[] { teacher };
        Map<String, Object> by = new LinkedHashMap<>();
        for (String s : STATUSES) {
            by.put(s, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT s.status, COUNT(*) AS cnt FROM lms_student s WHERE " + scope + " GROUP BY s.status", args)) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("byStatus", by);
        out.put("total", by.values().stream().mapToInt(v -> (Integer) v).sum());
        out.put("enrolledNoClass", jdbc.queryForObject("SELECT COUNT(*) FROM lms_student s WHERE s.status = 'ENROLLED' AND s.class_sn IS NULL AND " + scope, Integer.class, args));
        out.put("noAccount", jdbc.queryForObject("SELECT COUNT(*) FROM lms_student s WHERE s.status = 'ENROLLED' AND (s.userid IS NULL OR s.userid = '') AND " + scope, Integer.class, args));
        return out;
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLUMNS + FROM + " WHERE s.sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(LmsRows.normalize(rows.get(0)));
    }

    public Map<String, Object> detail(long sn) {
        Map<String, Object> s = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(s);
        out.put("intakes", LmsRows.normalize(jdbc.queryForList("SELECT sn, kind, status, source, created_at AS createdAt, reserved_at AS reservedAt, assigned_to AS assignedTo FROM lms_intake WHERE student_sn = ? ORDER BY sn DESC", sn)));
        out.put("attempts", LmsRows.normalize(jdbc.queryForList("SELECT a.sn, a.status, a.created_at AS createdAt, a.submitted_at AS submittedAt, a.total_score AS totalScore, a.max_score AS maxScore, t.title AS testTitle, "
                + "(SELECT d.sn FROM lms_diagnosis d WHERE d.attempt_sn = a.sn ORDER BY d.sn DESC LIMIT 1) AS diagnosisSn FROM lms_test_attempt a JOIN lms_level_test t ON t.sn = a.test_sn WHERE a.student_sn = ? ORDER BY a.sn DESC", sn)));
        out.put("diagnoses", LmsRows.normalize(jdbc.queryForList("SELECT d.sn, d.status, d.recommend_level AS recommendLevel, d.created_at AS createdAt, d.confirmed_at AS confirmedAt, d.confirmed_by AS confirmedBy, c.name AS confirmedClassName "
                + "FROM lms_diagnosis d LEFT JOIN lms_class c ON c.sn = d.confirmed_class_sn WHERE d.student_sn = ? ORDER BY d.sn DESC", sn)));
        out.put("classHistory", LmsRows.normalize(jdbc.queryForList("SELECT cs.sn, cs.class_sn AS classSn, c.name AS className, c.level_code AS levelCode, cs.joined_at AS joinedAt, cs.left_at AS leftAt "
                + "FROM lms_class_student cs JOIN lms_class c ON c.sn = cs.class_sn WHERE cs.student_sn = ? ORDER BY cs.joined_at DESC, cs.sn DESC", sn)));
        Map<String, Object> att = new LinkedHashMap<>();
        for (String k : List.of("PRESENT", "LATE", "ABSENT", "EXCUSED")) {
            att.put(k, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_attendance WHERE student_sn = ? GROUP BY status", sn)) {
            att.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        out.put("attendance", att);
        out.put("counselNotes", LmsRows.normalize(jdbc.queryForList("SELECT sn, counsel_at AS counselAt, channel, note, actor FROM lms_counsel_note WHERE student_sn = ? ORDER BY counsel_at DESC, sn DESC LIMIT 50", sn)));
        return out;
    }

    /** 수동 등록 (전화·방문). 보호자는 전화번호로 재사용. */
    @Transactional
    public Map<String, Object> create(Map<String, Object> b, String actor) {
        String name = req(b.get("name"), "학생 이름", 50);
        String guardianPhone = phone(b.get("guardianPhone"), true);
        String guardianName = opt(b.get("guardianName"), "보호자 이름", 50);
        String status = b.get("status") == null ? "PROSPECT" : String.valueOf(b.get("status")).toUpperCase();
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 " + STATUSES + " 중 하나여야 합니다.");
        }
        Long guardianSn = findGuardian(guardianPhone);
        if (guardianSn == null) {
            jdbc.update("INSERT INTO lms_guardian (name, phone, relation, alimtalk_optin) VALUES (?, ?, ?, ?)",
                    guardianName == null ? name + " 보호자" : guardianName, guardianPhone, opt(b.get("guardianRelation"), "관계", 20), "N".equals(b.get("alimtalkOptin")) ? "N" : "Y");
            guardianSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        }
        jdbc.update("INSERT INTO lms_student (name, school, grade, phone, guardian_sn, status, memo, enrolled_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                name, opt(b.get("school"), "학교", 50), opt(b.get("grade"), "학년", 10), phone(b.get("phone"), false), guardianSn, status, opt(b.get("memo"), "메모", 1000),
                "ENROLLED".equals(status) ? LocalDate.now() : null);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        String source = b.get("source") == null ? "VISIT" : String.valueOf(b.get("source")).toUpperCase();
        if (Boolean.TRUE.equals(b.get("createIntake")) || b.get("createIntake") == null) {
            // 접수 관리에서도 보이도록 전화·방문 접수 이력을 남긴다 (이미 상담한 건이므로 CONTACTED).
            jdbc.update("INSERT INTO lms_intake (kind, student_name, student_school, student_grade, guardian_name, guardian_phone, message, source, status, assigned_to, student_sn, privacy_consent) "
                    + "VALUES ('CONSULT', ?, ?, ?, ?, ?, ?, ?, 'CONTACTED', ?, ?, 'Y')",
                    name, opt(b.get("school"), "학교", 50), opt(b.get("grade"), "학년", 10), guardianName, guardianPhone, opt(b.get("memo"), "메모", 1000),
                    source.equals("PHONE") ? "PHONE" : "VISIT", actor, sn);
            long intakeSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            jdbc.update("INSERT INTO lms_intake_log (intake_sn, from_status, to_status, note, actor) VALUES (?, NULL, 'CONTACTED', ?, ?)", intakeSn, "운영자 직접 등록 (" + source + ")", actor);
        }
        log.info("student {} created by {} ({}, guardian {})", sn, actor, source, guardianSn);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> update(long sn, Map<String, Object> b, String actor) {
        Map<String, Object> s = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다."));
        String name = b.containsKey("name") ? req(b.get("name"), "학생 이름", 50) : (String) s.get("name");
        String status = b.get("status") == null ? (String) s.get("status") : String.valueOf(b.get("status")).toUpperCase();
        if (!STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 " + STATUSES + " 중 하나여야 합니다.");
        }
        String userid = b.containsKey("userid") ? opt(b.get("userid"), "계정", 30) : (String) s.get("userid");
        if (userid != null && !userid.equals(s.get("userid"))) {
            // 수강생 계정은 wiz_member 한 곳에만 있다 (학생 사이트 로그인·수강생 관리 공통). usert 는 수강생 테이블이 아니다.
            if (jdbc.queryForObject("SELECT COUNT(*) FROM wiz_member WHERE id = ?", Integer.class, userid) == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "학습 계정이 없습니다 (수강생 계정): " + userid);
            }
            List<Long> dup = jdbc.queryForList("SELECT sn FROM lms_student WHERE userid = ? AND sn <> ?", Long.class, userid, sn);
            if (!dup.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 다른 학생(#" + dup.get(0) + ")에 연결된 계정입니다: " + userid);
            }
        }
        jdbc.update("UPDATE lms_student SET name = ?, school = ?, grade = ?, phone = ?, status = ?, level_code = ?, memo = ?, userid = ?, "
                + "enrolled_at = CASE WHEN ? = 'ENROLLED' THEN COALESCE(enrolled_at, CURDATE()) ELSE enrolled_at END WHERE sn = ?",
                name, b.containsKey("school") ? opt(b.get("school"), "학교", 50) : s.get("school"), b.containsKey("grade") ? opt(b.get("grade"), "학년", 10) : s.get("grade"),
                b.containsKey("phone") ? phone(b.get("phone"), false) : s.get("phone"), status,
                b.containsKey("levelCode") ? opt(b.get("levelCode"), "레벨", 20) : s.get("levelCode"), b.containsKey("memo") ? opt(b.get("memo"), "메모", 1000) : s.get("memo"), userid, status, sn);
        if (("LEAVE".equals(status) || "WITHDRAWN".equals(status)) && s.get("classSn") != null) {
            jdbc.update("UPDATE lms_class_student SET left_at = CURDATE() WHERE student_sn = ? AND left_at IS NULL", sn);
            jdbc.update("UPDATE lms_student SET class_sn = NULL WHERE sn = ?", sn);
        }
        log.info("student {} updated by {}", sn, actor);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> updateGuardian(long sn, Map<String, Object> b, String actor) {
        Map<String, Object> s = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다."));
        String name = req(b.get("name"), "보호자 이름", 50);
        String ph = phone(b.get("phone"), true);
        String relation = opt(b.get("relation"), "관계", 20);
        String optin = "N".equals(b.get("alimtalkOptin")) ? "N" : "Y";
        String memo = opt(b.get("memo"), "메모", 500);
        Object gsn = s.get("guardianSn");
        if (gsn == null) {
            Long existing = findGuardian(ph);
            if (existing == null) {
                jdbc.update("INSERT INTO lms_guardian (name, phone, relation, alimtalk_optin, memo) VALUES (?, ?, ?, ?, ?)", name, ph, relation, optin, memo);
                existing = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            }
            jdbc.update("UPDATE lms_student SET guardian_sn = ? WHERE sn = ?", existing, sn);
        } else {
            jdbc.update("UPDATE lms_guardian SET name = ?, phone = ?, relation = ?, alimtalk_optin = ?, memo = ? WHERE sn = ?", name, ph, relation, optin, memo, gsn);
        }
        log.info("student {} guardian updated by {}", sn, actor);
        return detail(sn);
    }

    /** 반 이동/해제. 이전 반은 오늘 날짜로 left_at. */
    @Transactional
    public Map<String, Object> moveClass(long sn, Long classSn, String actor) {
        Map<String, Object> s = find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다."));
        if (classSn != null) {
            List<Map<String, Object>> cls = jdbc.queryForList("SELECT sn, status, capacity, level_code, (SELECT COUNT(*) FROM lms_class_student cs WHERE cs.class_sn = c.sn AND cs.left_at IS NULL) AS members FROM lms_class c WHERE sn = ?", classSn);
            if (cls.isEmpty() || !"ACTIVE".equals(cls.get(0).get("status"))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "활성 반이 아닙니다: " + classSn);
            }
            Object cap = cls.get(0).get("capacity");
            if (cap != null && ((Number) cls.get(0).get("members")).intValue() >= ((Number) cap).intValue() && !classSn.equals(s.get("classSn"))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "정원이 찬 반입니다: " + classSn);
            }
        }
        jdbc.update("UPDATE lms_class_student SET left_at = CURDATE() WHERE student_sn = ? AND left_at IS NULL" + (classSn == null ? "" : " AND class_sn <> ?"),
                classSn == null ? new Object[] { sn } : new Object[] { sn, classSn });
        if (classSn != null) {
            Integer open = jdbc.queryForObject("SELECT COUNT(*) FROM lms_class_student WHERE student_sn = ? AND class_sn = ? AND left_at IS NULL", Integer.class, sn, classSn);
            if (open == 0) {
                jdbc.update("INSERT INTO lms_class_student (class_sn, student_sn, joined_at) VALUES (?, ?, ?)", classSn, sn, LocalDate.now());
            }
            jdbc.update("UPDATE lms_student SET class_sn = ?, status = CASE WHEN status IN ('PROSPECT','TESTED') THEN 'ENROLLED' ELSE status END, enrolled_at = COALESCE(enrolled_at, CURDATE()) WHERE sn = ?", classSn, sn);
        } else {
            jdbc.update("UPDATE lms_student SET class_sn = NULL WHERE sn = ?", sn);
        }
        log.info("student {} moved to class {} by {}", sn, classSn, actor);
        return detail(sn);
    }

    @Transactional
    public Map<String, Object> addCounselNote(long sn, String channel, String note, String actor) {
        find(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다."));
        if (note == null || note.isBlank() || note.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "상담 내용은 1~4000자여야 합니다.");
        }
        String ch = channel == null ? null : channel.toUpperCase();
        if (ch != null && !List.of("PHONE", "VISIT", "KAKAO").contains(ch)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "channel 은 PHONE, VISIT, KAKAO 중 하나입니다.");
        }
        jdbc.update("INSERT INTO lms_counsel_note (student_sn, channel, note, actor) VALUES (?, ?, ?, ?)", sn, ch, note.strip(), actor);
        return detail(sn);
    }

    /** 학습 계정 검색 (연결용): 수강생 테이블(wiz_member)만 본다. */
    public List<Map<String, Object>> searchAccounts(String q) {
        if (q == null || q.strip().length() < 2) {
            return List.of();
        }
        String like = "%" + q.strip() + "%";
        return LmsRows.normalize(jdbc.queryForList("SELECT m.id AS userid, m.name AS username, m.hphone AS mobile, 'MEMBER' AS source, "
                + "(SELECT s.sn FROM lms_student s WHERE s.userid = m.id LIMIT 1) AS linkedStudentSn "
                + "FROM wiz_member m WHERE m.id LIKE ? OR m.name LIKE ? OR m.hphone LIKE ? ORDER BY m.name, m.id LIMIT 20", like, like, like));
    }

    // --- helpers -----------------------------------------------------------

    private Long findGuardian(String phone) {
        List<Long> rows = jdbc.queryForList("SELECT sn FROM lms_guardian WHERE phone = ? ORDER BY sn LIMIT 1", Long.class, phone);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String req(Object o, String label, int max) {
        String s = opt(o, label, max);
        if (s == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "은(는) 필수입니다.");
        }
        return s;
    }

    private static String opt(Object o, String label, int max) {
        if (o == null) {
            return null;
        }
        String s = String.valueOf(o).strip();
        if (s.isEmpty()) {
            return null;
        }
        if (s.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + "은(는) " + max + "자 이내여야 합니다.");
        }
        return s;
    }

    private static String phone(Object o, boolean required) {
        String digits = o == null ? "" : String.valueOf(o).replaceAll("[\\s\\-().]", "");
        if (digits.isEmpty()) {
            if (required) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "보호자 연락처는 필수입니다.");
            }
            return null;
        }
        if (!digits.matches("\\d{9,11}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "연락처는 숫자 9~11자리여야 합니다.");
        }
        return digits;
    }
}
