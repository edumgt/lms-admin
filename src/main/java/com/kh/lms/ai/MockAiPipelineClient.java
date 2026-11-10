package com.kh.lms.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 발주처 파이프라인 URL 이 없을 때 쓰는 목 어댑터. 입력 수치를 그대로 돌려주고 설명 문구 자리에는 표식을 넣는다.
 * 실제 수치 산출은 LMS 규칙 코드가 하고 AI 는 문구만 쓴다는 요구사항 2 의 구분을 그대로 흉내 낸다.
 */
public class MockAiPipelineClient implements AiPipelineClient {

    @Override
    public AiPipelineResponse submit(long jobSn, AiJobType type, Map<String, Object> payload) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mock", true);
        result.put("jobSn", jobSn);
        Object input = payload.get("input");
        switch (type) {
            case DIAGNOSIS -> {
                result.put("summaryText", "[MOCK 진단 문구] 영역별 점수를 바탕으로 취약 영역 보완 방향을 설명합니다. 실제 파이프라인 연동 후 교체됩니다.");
                result.put("weakAreas", pick(input, "weakAreas", List.of()));
            }
            case HOMEWORK -> {
                List<Map<String, Object>> items = new ArrayList<>();
                for (int i = 1; i <= 3; i++) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("no", i);
                    item.put("type", "MCQ");
                    item.put("question", "[MOCK 문항 " + i + "] 보충 영역 문제");
                    item.put("choices", List.of("A", "B", "C", "D"));
                    item.put("answer", "A");
                    items.add(item);
                }
                result.put("items", items);
            }
            case FEEDBACK -> result.put("draftText", "[MOCK 오답 피드백] 문항별 오답 원인과 복습 포인트 초안입니다.");
            case REPORT -> result.put("draftText", "[MOCK 리포트 문구] 출결·성취도·숙제·오답·다음 과제 수치를 설명하는 본문 초안입니다.");
        }
        return AiPipelineResponse.succeeded(result);
    }

    @SuppressWarnings("unchecked")
    private static Object pick(Object input, String key, Object dflt) {
        if (input instanceof Map<?, ?> m && m.get(key) != null) {
            return ((Map<String, Object>) m).get(key);
        }
        return dflt;
    }

    @Override
    public String name() {
        return "mock";
    }
}
