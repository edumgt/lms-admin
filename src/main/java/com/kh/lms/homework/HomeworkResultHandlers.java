package com.kh.lms.homework;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.kh.lms.ai.AiJobResultHandler;
import com.kh.lms.ai.AiJobType;

import tools.jackson.databind.ObjectMapper;

/** AI 큐 HOMEWORK / FEEDBACK 결과 반영. (HomeworkService 가 AiJobService 에 의존하므로 순환을 피해 JdbcTemplate 로 직접 쓴다.) */
public final class HomeworkResultHandlers {

    private HomeworkResultHandlers() {
    }

    /** HOMEWORK: result.items → lms_homework.content (DRAFT 이고 ai_job_sn 이 일치할 때만). */
    @Component
    public static class HomeworkItems implements AiJobResultHandler {
        private static final Logger log = LoggerFactory.getLogger(HomeworkItems.class);
        private final JdbcTemplate jdbc;
        private final ObjectMapper json;

        public HomeworkItems(JdbcTemplate jdbc, ObjectMapper json) {
            this.jdbc = jdbc;
            this.json = json;
        }

        @Override
        public AiJobType type() {
            return AiJobType.HOMEWORK;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void onSuccess(Map<String, Object> job, Map<String, Object> result) {
            if (job.get("ref_sn") == null || !(result.get("items") instanceof List<?> raw)) {
                return;
            }
            List<Map<String, Object>> items = HomeworkService.normalizeItems((List<Map<String, Object>>) raw);
            if (items.isEmpty()) {
                return;
            }
            int n = jdbc.update("UPDATE lms_homework SET content = ? WHERE sn = ? AND ai_job_sn = ? AND status = 'DRAFT'",
                    json.writeValueAsString(Map.of("items", items)), ((Number) job.get("ref_sn")).longValue(), ((Number) job.get("sn")).longValue());
            log.info("homework {} items from AI job {}: {}", job.get("ref_sn"), job.get("sn"), n == 1 ? items.size() + " applied" : "skipped");
        }
    }

    /** FEEDBACK: result.draftText → lms_homework_feedback.draft_text (ai_job_sn 일치, 미발행). */
    @Component
    public static class FeedbackDraft implements AiJobResultHandler {
        private static final Logger log = LoggerFactory.getLogger(FeedbackDraft.class);
        private final JdbcTemplate jdbc;

        public FeedbackDraft(JdbcTemplate jdbc) {
            this.jdbc = jdbc;
        }

        @Override
        public AiJobType type() {
            return AiJobType.FEEDBACK;
        }

        @Override
        public void onSuccess(Map<String, Object> job, Map<String, Object> result) {
            Object text = result.get("draftText") != null ? result.get("draftText") : result.get("text");
            if (job.get("ref_sn") == null || text == null || String.valueOf(text).isBlank()) {
                return;
            }
            int n = jdbc.update("UPDATE lms_homework_feedback SET draft_text = ? WHERE sn = ? AND ai_job_sn = ? AND status <> 'PUBLISHED'",
                    String.valueOf(text).strip(), ((Number) job.get("ref_sn")).longValue(), ((Number) job.get("sn")).longValue());
            log.info("feedback {} draft from AI job {}: {}", job.get("ref_sn"), job.get("sn"), n == 1 ? "applied" : "skipped");
        }
    }
}
