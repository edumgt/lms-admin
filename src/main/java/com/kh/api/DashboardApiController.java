package com.kh.api;

import java.util.LinkedHashMap;
import java.util.Map;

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

    public DashboardApiController(VwtableinfoSvc vwtableinfoSvc) {
        this.vwtableinfoSvc = vwtableinfoSvc;
    }

    @GetMapping("/api/dashboard")
    public Map<String, Object> dashboard() {
        vwtableinfo mvo = vwtableinfoSvc.selectMainDashBoard();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("members", ApiSupport.toLong(mvo.getContcnt()));
        summary.put("orders", ApiSupport.toLong(mvo.getTimecnt()));
        summary.put("courses", ApiSupport.toLong(mvo.getTodaycnt()));
        summary.put("bookSales", ApiSupport.toLong(mvo.getBkprice()));
        summary.put("courseSales", ApiSupport.toLong(mvo.getUsercnt()));
        summary.put("monthSales", ApiSupport.toLong(mvo.getLecprice2()));
        return Map.of("summary", summary);
    }
}
