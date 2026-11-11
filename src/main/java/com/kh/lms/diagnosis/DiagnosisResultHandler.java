package com.kh.lms.diagnosis;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.kh.lms.ai.AiJobResultHandler;
import com.kh.lms.ai.AiJobType;

/**
 * AI 큐 DIAGNOSIS 결과 → lms_diagnosis.summary_text. 결과 키는 summaryText(발주처 명세 확정 전 가정) 또는 draftText/text.
 * DiagnosisService 가 AiJobService 에 의존하므로(순환 방지) 여기서는 JdbcTemplate 로 직접 쓴다.
 * 확정됐거나 다른 작업으로 대체된 진단서(ai_job_sn 불일치)는 덮어쓰지 않는다.
 */
@Component
public class DiagnosisResultHandler implements AiJobResultHandler {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisResultHandler.class);
    private final JdbcTemplate jdbc;

    public DiagnosisResultHandler(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public AiJobType type() {
        return AiJobType.DIAGNOSIS;
    }

    @Override
    public void onSuccess(Map<String, Object> job, Map<String, Object> result) {
        Object ref = job.get("ref_sn");
        Object sn = job.get("sn");
        if (ref == null || sn == null) {
            return;
        }
        Object text = result.get("summaryText");
        if (text == null) {
            text = result.get("draftText");
        }
        if (text == null) {
            text = result.get("text");
        }
        if (text == null || String.valueOf(text).isBlank()) {
            return;
        }
        int n = jdbc.update("UPDATE lms_diagnosis SET summary_text = ? WHERE sn = ? AND ai_job_sn = ? AND status = 'DRAFT'",
                String.valueOf(text).strip(), ((Number) ref).longValue(), ((Number) sn).longValue());
        log.info("diagnosis {} summary from AI job {}: {}", ref, sn, n == 1 ? "applied" : "skipped (confirmed or superseded)");
    }
}
