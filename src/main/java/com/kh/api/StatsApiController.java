package com.kh.api;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.khsmart.kr.StatSvc;
import com.khsmart.kr.VmonthVO;

import edumgt.common.util.SearchVO;

/**
 * REST versions of the 통/집계 screens (and the dashboard charts).
 *
 * GET /api/stats/monthly-sales     -> 월별 추이        (legacy /MonthlyStat1)
 * GET /api/stats/course-enrollment -> 강좌별 수강인원  (legacy /MonthlyStat2)
 * GET /api/stats/exam-takers       -> 시험별 응시인원  (legacy /AreaCusStat)
 */
@RestController
@RequestMapping("/api/stats")
public class StatsApiController {

    private final StatSvc statSvc;

    public StatsApiController(StatSvc statSvc) {
        this.statSvc = statSvc;
    }

    @GetMapping("/monthly-sales")
    public Map<String, Object> monthlySales() {
        // Same window as StatCtr.MonthlyStatistics: 12 months back to next month.
        SimpleDateFormat yyyymm = new SimpleDateFormat("yyyyMM");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -12);
        SearchVO searchVO = new SearchVO();
        searchVO.setIndate1(yyyymm.format(cal.getTime()));
        cal.add(Calendar.MONTH, 13);
        searchVO.setIndate2(yyyymm.format(cal.getTime()));

        return Map.of(
                "taxSales", monthly(statSvc.selectMonthlyStatistics(searchVO)),
                "orderSales", monthly(statSvc.selectMonthlyStatisticsLeft(searchVO)));
    }

    @GetMapping("/course-enrollment")
    public Map<String, Object> courseEnrollment() {
        SearchVO searchVO = new SearchVO();
        searchVO.setIndate1("0");
        searchVO.setIndate2("1000");
        List<Map<String, Object>> items = statSvc.selectMonthlyStatistics2(searchVO).stream()
                .map(row -> (VmonthVO) row)
                .map(v -> Map.<String, Object>of("course", nz(v.getPayment()), "count", ApiSupport.toLong(v.getCnt())))
                .toList();
        return Map.of("items", items);
    }

    @GetMapping("/exam-takers")
    public Map<String, Object> examTakers() {
        List<Map<String, Object>> items = statSvc.selectAreaCusStat().stream()
                .map(row -> (VmonthVO) row)
                .map(v -> Map.<String, Object>of("exam", nz(v.getArea()), "count", ApiSupport.toLong(v.getCnt())))
                .toList();
        return Map.of("items", items);
    }

    private static List<Map<String, Object>> monthly(List<?> rows) {
        return rows.stream()
                .map(row -> (VmonthVO) row)
                .map(v -> Map.<String, Object>of("month", nz(v.getPaymonth()), "amount", ApiSupport.toLong(v.getPay())))
                .toList();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
