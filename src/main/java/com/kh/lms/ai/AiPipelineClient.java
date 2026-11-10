package com.kh.lms.ai;

import java.util.Map;

/**
 * 발주처 AI 진단·생성 파이프라인 어댑터.
 * 구현: {@link HttpAiPipelineClient}(app.ai.pipeline.url 설정 시) / {@link MockAiPipelineClient}(미설정 시, 개발·QA).
 * payload 는 이미 {@link Deidentifier} 를 거친 비식별 JSON 이다. 구현체는 이름·연락처를 다시 넣어서는 안 된다.
 */
public interface AiPipelineClient {

    /** 동기 호출. 네트워크·서버 오류는 예외로 던지면 서비스가 FAILED 로 기록하고 재시도한다. */
    AiPipelineResponse submit(long jobSn, AiJobType type, Map<String, Object> payload);

    /** 로그·화면 표시용 어댑터 이름 */
    String name();
}
