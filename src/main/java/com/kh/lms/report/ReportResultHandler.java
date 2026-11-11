package com.kh.lms.report;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.kh.lms.ai.AiJobResultHandler;
import com.kh.lms.ai.AiJobType;

/** AI 큐 REPORT 결과 → lms_report.draft_text (DRAFT 이고 ai_job_sn 일치). */
@Component
public class ReportResultHandler implements AiJobResultHandler {

    private static final Logger log = LoggerFactory.getLogger(ReportResultHandler.class);
    private final JdbcTemplate jdbc;

    public ReportResultHandler(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public AiJobType type() {
        return AiJobType.REPORT;
    }

    @Override
    public void onSuccess(Map<String, Object> job, Map<String, Object> result) {
        Object text = result.get("draftText") != null ? result.get("draftText") : result.get("text");
        if (job.get("ref_sn") == null || text == null || String.valueOf(text).isBlank()) {
            return;
        }
        int n = jdbc.update("UPDATE lms_report SET draft_text = ? WHERE sn = ? AND ai_job_sn = ? AND status = 'DRAFT'",
                String.valueOf(text).strip(), ((Number) job.get("ref_sn")).longValue(), ((Number) job.get("sn")).longValue());
        log.info("report {} draft from AI job {}: {}", job.get("ref_sn"), job.get("sn"), n == 1 ? "applied" : "skipped");
    }
}
