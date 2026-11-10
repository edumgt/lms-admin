package com.kh.lms.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.kh.lms.LmsSchemaCheck;

/** 주기적으로 lms_ai_job 큐를 비운다. 스키마가 없으면 조용히 건너뛴다. */
@Component
public class AiJobWorker {

    private static final Logger log = LoggerFactory.getLogger(AiJobWorker.class);

    private final AiJobService service;
    private final AiPipelineProperties props;
    private final LmsSchemaCheck schema;

    public AiJobWorker(AiJobService service, AiPipelineProperties props, LmsSchemaCheck schema) {
        this.service = service;
        this.props = props;
        this.schema = schema;
    }

    @Scheduled(fixedDelayString = "${app.ai.worker-delay-ms:15000}", initialDelayString = "${app.ai.worker-initial-delay-ms:20000}")
    public void tick() {
        if (!props.isWorkerEnabled() || schema.currentVersion() < LmsSchemaCheck.REQUIRED_VERSION) {
            return;
        }
        try {
            int n = service.processDue(props.getWorkerBatch());
            if (n > 0) {
                log.info("AI job worker processed {} job(s)", n);
            }
        } catch (RuntimeException e) {
            log.error("AI job worker tick failed: {}", e.getMessage(), e);
        }
    }
}
