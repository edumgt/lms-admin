package com.kh.lms.leveltest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 제출된 레벨테스트를 주기적으로 자동채점한다 (운영자가 화면에서 누르지 않아도 진단서까지 이어지도록). */
@Component
public class ScoringWorker {

    private static final Logger log = LoggerFactory.getLogger(ScoringWorker.class);
    private final LevelTestService levelTests;
    private final boolean enabled;

    public ScoringWorker(LevelTestService levelTests, @Value("${app.leveltest.auto-score:true}") boolean enabled) {
        this.levelTests = levelTests;
        this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${app.leveltest.auto-score-delay-ms:30000}", initialDelayString = "${app.leveltest.auto-score-initial-delay-ms:30000}")
    public void run() {
        if (!enabled) {
            return;
        }
        try {
            int n = levelTests.scorePending(10);
            if (n > 0) {
                log.info("auto-scored {} attempt(s)", n);
            }
        } catch (RuntimeException e) {
            log.warn("auto-score sweep failed: {}", e.getMessage());
        }
    }
}
