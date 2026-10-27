package com.kh.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ultarischool.course.CourseExample;
import com.ultarischool.course.CourseSvc;
import com.ultarischool.course.CourseVO;

import jakarta.servlet.http.HttpServletRequest;

/**
 * GET /api/courses - REST version of the legacy /courseList (강좌정보관리) screen.
 */
@RestController
public class CourseApiController {

    private final CourseSvc courseSvc;
    private final ApiSupport api;

    public CourseApiController(CourseSvc courseSvc, ApiSupport api) {
        this.courseSvc = courseSvc;
        this.api = api;
    }

    @GetMapping("/api/courses")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(defaultValue = "") String title) {
        api.requirePermission(request, "course/list");

        CourseExample example = new CourseExample();
        example.setPage(Math.max(page, 1));
        example.setDisplayRowCount(ApiSupport.pageSize(size));
        example.setTitle(title.trim());
        example.setTypecode("");
        example.setOrderKeyword("");
        example.pageCalculate(courseSvc.countAllCourseHtt(example));

        List<Map<String, Object>> items = courseSvc.selectAllCourseHtt(example).stream()
                .map(CourseApiController::toItem)
                .toList();
        return api.page(example, items);
    }

    private static Map<String, Object> toItem(CourseVO c) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("sn", c.getSn());
        item.put("title", c.getLecname());
        item.put("wdate", c.getWdate());
        item.put("visible", c.getInfo_use());
        item.put("bannerImage", c.getLecimg_r());
        return item;
    }
}
