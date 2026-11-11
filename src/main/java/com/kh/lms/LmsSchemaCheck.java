package com.kh.lms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 공유 MariaDB 의 LMS 통합 스키마는 lms-student 레포(DB 소유자)의 db/migration 이 만든다.
 * 이 레포는 스키마를 바꾸지 않고, 기동 시 필요한 버전이 있는지만 확인해 없으면 크게 경고한다.
 * (lms-student 컨테이너를 먼저 띄우면 해결된다.)
 */
@Component
public class LmsSchemaCheck {

    /** 이 빌드의 코드가 기대하는 lms_schema_version 최소값. 스키마가 올라가면 함께 올린다. */
    public static final int REQUIRED_VERSION = 2;

    private static final Logger log = LoggerFactory.getLogger(LmsSchemaCheck.class);

    private final JdbcTemplate jdbc;
    private volatile int currentVersion = -1;

    public LmsSchemaCheck(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void check() {
        try {
            Integer v = jdbc.queryForObject("SELECT COALESCE(MAX(version), 0) FROM lms_schema_version", Integer.class);
            currentVersion = v == null ? 0 : v;
        } catch (RuntimeException e) {
            currentVersion = 0;
        }
        if (currentVersion < REQUIRED_VERSION) {
            log.error("LMS schema version {} is below required {}. Start the lms-student backend first; "
                    + "it owns db/migration and creates the lms_* tables. LMS APIs (/api/ai, /api/roles, /api/rules) "
                    + "will fail until then.", currentVersion, REQUIRED_VERSION);
        } else {
            log.info("LMS schema version {} OK (required {})", currentVersion, REQUIRED_VERSION);
        }
    }

    public int currentVersion() {
        return currentVersion;
    }
}
