package com.kh.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ultarischool.vwtableinfo.VwtableinfoSvc;
import com.ultarischool.vwtableinfo.vwtableinfo;

/**
 * GET /api/dashboard - the summary tiles of the legacy /statdash screen.
 * The dashboard charts use the /api/stats/** endpoints (StatsApiController).
 */
@RestController
public class DashboardApiController {

    private final VwtableinfoSvc vwtableinfoSvc;
    private final JdbcTemplate jdbc;

    public DashboardApiController(VwtableinfoSvc vwtableinfoSvc, JdbcTemplate jdbc) {
        this.vwtableinfoSvc = vwtableinfoSvc;
        this.jdbc = jdbc;
    }

    @GetMapping("/api/dashboard")
    public Map<String, Object> dashboard() {
        vwtableinfo mvo = vwtableinfoSvc.selectMainDashBoard();

        Map<String, Object> summary = new LinkedHashMap<>();
        // A linked LMS student is already represented by the online member account.
        // Count only students without an active account as additional offline people.
        long onlineMembers = count("SELECT COUNT(*) FROM wiz_member WHERE bgubun IS NULL OR bgubun <> '탈퇴'");
        long offlineMembers = count("SELECT COUNT(*) FROM lms_student s WHERE s.status <> 'WITHDRAWN' AND NOT EXISTS ("
                + "SELECT 1 FROM wiz_member m WHERE m.id = s.userid AND (m.bgubun IS NULL OR m.bgubun <> '탈퇴'))");
        summary.put("members", onlineMembers);
        summary.put("offlineMembers", offlineMembers);
        summary.put("consultingMembers", onlineMembers + offlineMembers);
        summary.put("offlineClasses", count("SELECT COUNT(*) FROM lms_class WHERE status = 'ACTIVE'"));
        summary.put("offlineClassesTotal", count("SELECT COUNT(*) FROM lms_class"));
        summary.put("orders", ApiSupport.toLong(mvo.getTimecnt()));
        summary.put("courses", ApiSupport.toLong(mvo.getTodaycnt()));
        summary.put("bookSales", ApiSupport.toLong(mvo.getBkprice()));
        summary.put("courseSales", ApiSupport.toLong(mvo.getUsercnt()));
        summary.put("monthSales", ApiSupport.toLong(mvo.getLecprice2()));
        return Map.of("summary", summary);
    }

    private long count(String sql) {
        return jdbc.queryForObject(sql, Long.class);
    }
}
