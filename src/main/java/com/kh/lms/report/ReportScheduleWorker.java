package com.kh.lms.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 주 2회(기본 WED,SAT 18:00) 리포트 자동 생성. 생성만 하고 승인·발송은 사람이 한다. */
@Component
public class ReportScheduleWorker {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduleWorker.class);
    private final ReportService reports;
    private final boolean enabled;

    public ReportScheduleWorker(ReportService reports, @Value("${app.report.schedule-enabled:true}") boolean enabled) {
        this.reports = reports;
        this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${app.report.schedule-delay-ms:300000}", initialDelayString = "${app.report.schedule-initial-delay-ms:60000}")
    public void run() {
        if (!enabled) {
            return;
        }
        try {
            int n = reports.runDueSchedules();
            if (n > 0) {
                log.info("scheduled reports generated: {}", n);
            }
        } catch (RuntimeException e) {
            log.warn("report schedule sweep failed: {}", e.getMessage());
        }
    }
}
