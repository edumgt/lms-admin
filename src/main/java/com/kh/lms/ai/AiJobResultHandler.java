package com.kh.lms.ai;

import java.util.Map;

/**
 * 작업 종류별 결과 반영 훅. 진단서·숙제·피드백·리포트 기능이 구현되면 각자 @Component 로 등록한다.
 * (예: DIAGNOSIS 성공 → lms_diagnosis.summary_text 갱신). 등록된 핸들러가 없으면 결과는 lms_ai_job 에만 남는다.
 */
public interface AiJobResultHandler {

    AiJobType type();

    /** job 은 lms_ai_job 한 행(student_sn, ref_table, ref_sn 포함), result 는 파이프라인 결과 JSON. 예외를 던지면 FAILED 로 기록된다. */
    void onSuccess(Map<String, Object> job, Map<String, Object> result);
}
