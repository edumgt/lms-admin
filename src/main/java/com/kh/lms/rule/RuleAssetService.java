package com.kh.lms.rule;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 발주처 제공 룰·프롬프트·템플릿 보관·갱신 (lms_rule_asset). 코드별로 활성 버전은 하나다. */
@Service
public class RuleAssetService {

    private final JdbcTemplate jdbc;

    public RuleAssetService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Map<String, Object>> active(String code) {
        try {
            List<Map<String, Object>> rows = jdbc.queryForList(
                    "SELECT sn, kind, code, version, title, content, active, created_by, created_at FROM lms_rule_asset WHERE code = ? AND active = 'Y' LIMIT 1", code);
            return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
        } catch (DataAccessException e) {
            return Optional.empty(); // 스키마 미적용
        }
    }

    public List<Map<String, Object>> list(String kind, String code) {
        String sql = "SELECT sn, kind, code, version, title, active, created_by, created_at, CHAR_LENGTH(content) AS content_length FROM lms_rule_asset WHERE 1=1";
        List<Object> args = new java.util.ArrayList<>();
        if (kind != null && !kind.isBlank()) {
            sql += " AND kind = ?";
            args.add(kind.toUpperCase());
        }
        if (code != null && !code.isBlank()) {
            sql += " AND code = ?";
            args.add(code);
        }
        return jdbc.queryForList(sql + " ORDER BY code, version DESC", args.toArray());
    }

    public Optional<Map<String, Object>> find(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM lms_rule_asset WHERE sn = ?", sn);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /** 새 버전 추가. activate=true 면 같은 코드의 다른 버전을 비활성화한다. */
    @Transactional
    public long addVersion(String kind, String code, String title, String content, boolean activate, String actor) {
        Integer next = jdbc.queryForObject("SELECT COALESCE(MAX(version), 0) + 1 FROM lms_rule_asset WHERE code = ?", Integer.class, code);
        if (activate) {
            jdbc.update("UPDATE lms_rule_asset SET active = 'N' WHERE code = ?", code);
        }
        jdbc.update("INSERT INTO lms_rule_asset (kind, code, version, title, content, active, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)",
                kind.toUpperCase(), code, next, title, content, activate ? "Y" : "N", actor);
        return jdbc.queryForObject("SELECT sn FROM lms_rule_asset WHERE code = ? AND version = ?", Long.class, code, next);
    }

    @Transactional
    public void activate(long sn) {
        Map<String, Object> row = find(sn).orElseThrow(() -> new IllegalArgumentException("asset not found: " + sn));
        jdbc.update("UPDATE lms_rule_asset SET active = 'N' WHERE code = ?", row.get("code"));
        jdbc.update("UPDATE lms_rule_asset SET active = 'Y' WHERE sn = ?", sn);
    }
}
