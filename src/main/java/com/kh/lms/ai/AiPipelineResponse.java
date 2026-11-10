package com.kh.lms.ai;

import java.util.Map;

/**
 * 파이프라인 응답의 공통 형태.
 * status: SUCCEEDED(result 포함) | ACCEPTED(비동기, externalId 로 콜백 대기) | FAILED(error)
 */
public record AiPipelineResponse(String status, Map<String, Object> result, String externalId, String error) {

    public static AiPipelineResponse succeeded(Map<String, Object> result) {
        return new AiPipelineResponse("SUCCEEDED", result, null, null);
    }

    public static AiPipelineResponse accepted(String externalId) {
        return new AiPipelineResponse("ACCEPTED", null, externalId, null);
    }

    public static AiPipelineResponse failed(String error) {
        return new AiPipelineResponse("FAILED", null, null, error);
    }

    public boolean isSucceeded() {
        return "SUCCEEDED".equalsIgnoreCase(status);
    }

    public boolean isAccepted() {
        return "ACCEPTED".equalsIgnoreCase(status);
    }
}
