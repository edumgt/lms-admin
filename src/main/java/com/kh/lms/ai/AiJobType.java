package com.kh.lms.ai;

/** 발주처 AI 파이프라인에 요청하는 작업 종류. 각 종류는 lms_rule_asset 의 활성 프롬프트 코드를 하나 쓴다. */
public enum AiJobType {
    /** 레벨테스트 결과 → 진단서 설명 문구 */
    DIAGNOSIS("DIAGNOSIS_PROMPT", "lms_diagnosis"),
    /** 진단 결과 → 보충 숙제 문항 */
    HOMEWORK("HOMEWORK_PROMPT", "lms_homework"),
    /** 숙제 오답 → 피드백 초안 */
    FEEDBACK("FEEDBACK_PROMPT", "lms_homework_feedback"),
    /** 기간 집계 수치 → 학부모 리포트 문구 초안 */
    REPORT("REPORT_PROMPT", "lms_report");

    public final String promptCode;
    public final String defaultRefTable;

    AiJobType(String promptCode, String defaultRefTable) {
        this.promptCode = promptCode;
        this.defaultRefTable = defaultRefTable;
    }

    public static AiJobType parse(String s) {
        if (s == null) {
            return null;
        }
        try {
            return valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
