package com.kh.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ultarischool.usert.UsertSvc;
import com.ultarischool.usert.UsertVO;
import com.ultarischool.usert.usertExample;

import jakarta.servlet.http.HttpServletRequest;

/**
 * GET /api/students - REST version of the legacy /studentList (수강생 관리) screen.
 */
@RestController
public class StudentApiController {

    private final UsertSvc usertSvc;
    private final ApiSupport api;

    public StudentApiController(UsertSvc usertSvc, ApiSupport api) {
        this.usertSvc = usertSvc;
        this.api = api;
    }

    @GetMapping("/api/students")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(defaultValue = "") String username,
                                    @RequestParam(defaultValue = "") String userid,
                                    @RequestParam(defaultValue = "회원") String signout) {
        api.requirePermission(request, "usert/studentList");

        usertExample example = new usertExample();
        example.setPage(Math.max(page, 1));
        example.setDisplayRowCount(ApiSupport.pageSize(size));
        example.setUsername(username.trim());
        example.setUserid(userid.trim());
        example.setSignout(signout);
        example.pageCalculate(usertSvc.selectCountByUsertypecode(example));

        List<Map<String, Object>> items = usertSvc.selUserlistKh(example).stream()
                .map(StudentApiController::toItem)
                .toList();
        return api.page(example, items);
    }

    private static Map<String, Object> toItem(UsertVO u) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("userid", u.getUserid());
        item.put("username", u.getUsername());
        item.put("signout", u.getSignout());
        item.put("email", u.getEmail());
        item.put("mobile", u.getMobile());
        item.put("sns", u.getHomepage());
        item.put("regdate", u.getRegdate());
        item.put("lastLogin", u.getLogindate());
        return item;
    }
}
