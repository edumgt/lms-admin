package com.kh.lms.role;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * 강사(TEACHER) 조회 범위: 담당 반(lms_class.teacher_userid)에 현재 소속된 학생과 그 학생의 숙제·리포트·AI 작업만.
 * OWNER/COUNSELOR 는 전체. 서비스의 목록·통계 메서드는 {@code teacher} 인자가 null 이면 전체, 값이 있으면 이 범위로 좁힌다.
 * 단건 조회·변경은 컨트롤러에서 {@link #requireStudent}/{@link #requireClass} 로 막는다 (범위 밖은 403).
 */
@Component
public class TeacherScope {

    /** 학생 테이블 별칭이 {@code s} 인 쿼리에 붙이는 조건. 바인드 변수 1개(강사 userid). */
    public static final String STUDENT = "s.class_sn IN (SELECT tc.sn FROM lms_class tc WHERE tc.teacher_userid = ?)";

    /** student_sn 컬럼만 있는 쿼리용. {@code %s} 에 컬럼명을 넣는다. 바인드 변수 1개. */
    public static final String STUDENT_SN_IN = "%s IN (SELECT ts.sn FROM lms_student ts JOIN lms_class tc ON tc.sn = ts.class_sn WHERE tc.teacher_userid = ?)";

    private final JdbcTemplate jdbc;

    public TeacherScope(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** 강사면 userid, 아니면 null (범위 제한 없음). */
    public static String of(LmsRole role, String userid) {
        return role == LmsRole.TEACHER ? userid : null;
    }

    public boolean ownsStudent(long studentSn, String teacher) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM lms_student s WHERE s.sn = ? AND " + STUDENT, Integer.class, studentSn, teacher);
        return n != null && n > 0;
    }

    /** teacher 가 null 이면 통과. 학생이 없거나(null) 담당 반 학생이 아니면 403. */
    public void requireStudent(Long studentSn, String teacher) {
        if (teacher == null) {
            return;
        }
        if (studentSn == null || !ownsStudent(studentSn, teacher)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 반 학생이 아닙니다.");
        }
    }

    /** teacher 가 null 이면 통과. 담당 반이 아니면 403. */
    public void requireClass(Long classSn, String teacher) {
        if (teacher == null) {
            return;
        }
        Integer n = classSn == null ? Integer.valueOf(0)
                : jdbc.queryForObject("SELECT COUNT(*) FROM lms_class WHERE sn = ? AND teacher_userid = ?", Integer.class, classSn, teacher);
        if (n == null || n == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "담당 반이 아닙니다.");
        }
    }
}
