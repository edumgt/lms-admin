package com.kh.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import edumgt.common.util.PageVO;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /api/screens/{screen} - JSON adapter over the legacy list controllers (strangler migration).
 *
 * The legacy @Controller for /{screen} is invoked in-process, without rendering its JSP, so its search
 * binding, permission check (tuserpermi -> "common/Permi") and paging stay exactly as they are.
 * The model's lists and paging come back as JSON:
 *   { page, size, totalPages, totalItems, lists: { listview: [...], courseList: [...] }, objects: { faqinfo: {...} } }
 * Query parameters are passed through (page, displayRowCount, search fields …).
 * The legacy code reads USERID/USERTYPE from the session; it gets a request-scoped session filled
 * from the JWT, so no server session is created.
 */
@RestController
public class ScreenApiController {

    /** Legacy list screens exposed through the adapter (whitelist). */
    static final Set<String> SCREENS = Set.of(
            "usercodeList", "etcgoList", "staffList", "chapterList", "worklist",
            "CosUserList", "ExamUserList", "BookUserList", "CosExUserList",
            "khqslist", "surveyList", "surveypoolList", "selectVwResponse",
            "productList", "basketList", "bbsList", "StudyPList", "bunbanList", "slbannerList",
            // detail / form screens (read side of the SPA forms; saving goes to the legacy *Save endpoints)
            "usercodeRead", "codetForm", "slbannerRead", "slbannerForm", "chapterRead", "chapterForm",
            "productRead", "productForm", "courseRead", "courseForm", "surveyRead", "surveyForm",
            "bunbanForm", "basketOne", "studentRead",
            // remaining screens: permissions, calendar, uploads, class assignment, posts, questions, exam results
            "MemberPermi", "calendar", "vwcal", "newcal", "excelbookupload", "exceltup", "hwpdev1", "bunbanRead",
            "bbsRead", "bbsForm", "khqsread", "khqsform", "qstnRead", "selectVwResponseOne",
            "CosUserForm", "ExamUserForm", "BookUserForm");

    private static final String PERMISSION_DENIED_VIEW = "common/Permi";
    private static final Pattern SECRET_FIELD = Pattern.compile("(?i).*(passwd|password|userpw|pwd|secret|token).*");

    private static final Gson GSON = new GsonBuilder()
            .setExclusionStrategies(new ExclusionStrategy() {
                @Override
                public boolean shouldSkipField(FieldAttributes f) {
                    return SECRET_FIELD.matcher(f.getName()).matches()
                            || MultipartFile.class.isAssignableFrom(f.getDeclaredClass())
                            || f.getName().startsWith("uploadfile");
                }

                @Override
                public boolean shouldSkipClass(Class<?> clazz) {
                    return MultipartFile.class.isAssignableFrom(clazz);
                }
            })
            .create();

    private final RequestMappingHandlerMapping handlerMapping;
    private final RequestMappingHandlerAdapter handlerAdapter;
    private final ApiSupport api;

    public ScreenApiController(@Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping,
                               RequestMappingHandlerAdapter handlerAdapter, ApiSupport api) {
        this.handlerMapping = handlerMapping;
        this.handlerAdapter = handlerAdapter;
        this.api = api;
    }

    @GetMapping("/api/screens/{screen}")
    public ResponseEntity<String> screen(@PathVariable String screen, HttpServletRequest request,
                                         HttpServletResponse response) throws Exception {
        if (!SCREENS.contains(screen)) {
            return error(HttpStatus.NOT_FOUND, "지원하지 않는 화면입니다.");
        }

        Claims claims = api.claims(request);
        LegacyScreenRequest legacy = new LegacyScreenRequest(request, "/" + screen, claims.getSubject(),
                claims.get(JwtProvider.CLAIM_USERTYPE, String.class));

        // Routing the inner request rewrites request attributes (parsed path, best-matching pattern,
        // producible media types …); restore them so this controller's own response is unaffected.
        Map<String, Object> savedAttributes = snapshotAttributes(request);
        ModelAndView mav;
        try {
            ServletRequestPathUtils.parseAndCache(legacy);
            HandlerExecutionChain chain = handlerMapping.getHandler(legacy);
            if (chain == null) {
                return error(HttpStatus.NOT_FOUND, "화면을 찾을 수 없습니다.");
            }
            mav = handlerAdapter.handle(legacy, response, chain.getHandler());
        } finally {
            restoreAttributes(request, savedAttributes);
        }

        if (mav == null) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "화면 데이터를 만들지 못했습니다.");
        }
        String view = mav.getViewName();
        if (PERMISSION_DENIED_VIEW.equals(view)) {
            return error(HttpStatus.FORBIDDEN, "이 메뉴에 대한 권한이 없습니다.");
        }
        if (view != null && view.startsWith("redirect:")) {
            return error(HttpStatus.CONFLICT, "이 화면은 목록 데이터를 제공하지 않습니다.");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        Map<String, Object> lists = new LinkedHashMap<>();
        Map<String, Object> objects = new LinkedHashMap<>();
        PageVO paging = null;
        for (Map.Entry<String, Object> e : mav.getModel().entrySet()) {
            Object v = e.getValue();
            if (v == null || e.getKey().startsWith("org.springframework.")) {
                continue; // BindingResult entries
            }
            if (v instanceof List<?>) {
                lists.put(e.getKey(), v);
            } else if (v instanceof PageVO p) {
                if (paging == null || "searchVO".equals(e.getKey())) {
                    paging = p;
                }
            } else {
                objects.put(e.getKey(), v); // the record shown by a detail screen, plus scalar attributes
            }
        }
        body.put("page", paging != null ? paging.getPage() : 1);
        body.put("size", paging != null ? paging.getDisplayRowCount() : null);
        body.put("totalPages", paging != null ? paging.getTotPage() : null);   // null: screen is not paged
        body.put("totalItems", paging != null ? paging.getTotRow() : null);
        body.put("lists", lists);
        body.put("objects", objects);

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(GSON.toJson(body));
    }

    private static Map<String, Object> snapshotAttributes(HttpServletRequest request) {
        Map<String, Object> saved = new HashMap<>();
        for (String name : Collections.list(request.getAttributeNames())) {
            saved.put(name, request.getAttribute(name));
        }
        return saved;
    }

    private static void restoreAttributes(HttpServletRequest request, Map<String, Object> saved) {
        for (String name : new ArrayList<>(Collections.list(request.getAttributeNames()))) {
            if (!saved.containsKey(name)) {
                request.removeAttribute(name);
            }
        }
        saved.forEach(request::setAttribute);
    }

    private static ResponseEntity<String> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(GSON.toJson(Map.of("error", status.name(), "message", message)));
    }
}
