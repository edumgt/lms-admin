package com.kh.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Small idempotent schema fixes applied at startup (works for fresh and existing DB volumes).
 */
@Component
public class SchemaMigrations {

    private static final Logger log = LoggerFactory.getLogger(SchemaMigrations.class);

    private final JdbcTemplate jdbc;

    public SchemaMigrations(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void apply() {
        // BCrypt hashes are 60 chars; wiz_admin.passwd was varchar(50) for MD5.
        Integer length = jdbc.queryForObject(
                "SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wiz_admin' AND COLUMN_NAME = 'passwd'",
                Integer.class);
        if (length != null && length < 100) {
            jdbc.execute("ALTER TABLE wiz_admin MODIFY passwd VARCHAR(100)");
            log.info("Widened wiz_admin.passwd from {} to 100 chars for BCrypt", length);
        }
    }
}
