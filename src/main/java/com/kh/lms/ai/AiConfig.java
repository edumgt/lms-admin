package com.kh.lms.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(AiPipelineProperties.class)
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    public AiPipelineClient aiPipelineClient(AiPipelineProperties props, ObjectMapper json) {
        if (props.getPipelineUrl() == null || props.getPipelineUrl().isBlank()) {
            log.warn("AI_PIPELINE_URL not set: using mock AI pipeline adapter (results are placeholders)");
            return new MockAiPipelineClient();
        }
        log.info("AI pipeline adapter: {}", props.getPipelineUrl());
        return new HttpAiPipelineClient(json, props.getPipelineUrl(), props.getPipelineToken(), props.getTimeoutSeconds());
    }
}
