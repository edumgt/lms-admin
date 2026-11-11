package com.kh.lms.homework;

import java.time.LocalTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 마감이 지난 미제출 숙제를 주기적으로 보호자에게 알린다 (배포 건당 1회, HomeworkService.notifyOverdue).
 * 밤늦게 알림이 가지 않도록 09~21시에만 보낸다. app.homework.overdue-notify-enabled=false 로 끌 수 있다.
 */
@Component
public class HomeworkOverdueWorker {

    private static final Logger log = LoggerFactory.getLogger(HomeworkOverdueWorker.class);
    private final HomeworkService homework;
    private final boolean enabled;

    public HomeworkOverdueWorker(HomeworkService homework, @Value("${app.homework.overdue-notify-enabled:true}") boolean enabled) {
        this.homework = homework;
        this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${app.homework.overdue-notify-delay-ms:600000}", initialDelayString = "${app.homework.overdue-notify-initial-delay-ms:90000}")
    public void run() {
        LocalTime now = LocalTime.now();
        if (!enabled || now.isBefore(LocalTime.of(9, 0)) || now.isAfter(LocalTime.of(21, 0))) {
            return;
        }
        try {
            homework.notifyOverdue(null, "AUTO");
        } catch (RuntimeException e) {
            log.warn("homework overdue sweep failed: {}", e.getMessage());
        }
    }
}
