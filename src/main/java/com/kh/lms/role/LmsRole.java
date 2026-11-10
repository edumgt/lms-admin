package com.kh.lms.role;

/**
 * 운영 시스템 역할 (요구사항 2-3 계정·권한 관리).
 * 기본값은 wiz_admin.permi(JWT usertype) 에서 유도하고, lms_staff_role 행이 있으면 그 값이 우선한다.
 */
public enum LmsRole {
    /** 대표: 모든 조회·수정, 반 배정 최종 확인, 권한 부여 */
    OWNER,
    /** 상담실장: 접수·학생·리포트 승인·발송 */
    COUNSELOR,
    /** 강사: 출석부, 숙제 배포·회수, 오답 피드백, 담당 반 조회 */
    TEACHER;

    /** 레거시 usertype 코드 매핑: SA 슈퍼관리자·SC 사업관리자 → OWNER, SB 운영관리자 → COUNSELOR, TT 튜터 → TEACHER */
    public static LmsRole fromUsertype(String usertype) {
        if (usertype == null) {
            return null;
        }
        return switch (usertype.trim().toUpperCase()) {
            case "SA", "SC" -> OWNER;
            case "SB" -> COUNSELOR;
            case "TT" -> TEACHER;
            default -> null;
        };
    }

    public static LmsRole parse(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LmsRole.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
