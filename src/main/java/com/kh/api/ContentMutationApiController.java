package com.kh.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.khsmart.survey.Survey;
import com.khsmart.survey.SurveySvc;
import com.ultarischool.chapter.ChapterSvc;
import com.ultarischool.chapter.ChapterVO;
import com.ultarischool.course.CourseSvc;
import com.ultarischool.course.CourseVO;
import com.ultarischool.product.ProductSvc;
import com.ultarischool.product.product;

import edumgt.common.util.FileUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Write API for the content-management forms.  These endpoints deliberately accept multipart
 * bodies because the original forms support images and attachments.  They use the same service
 * methods and file locations as the JSP controllers, but are authenticated exclusively by JWT
 * and never create a legacy HTTP session.
 */
@RestController
@RequestMapping("/api/content")
public class ContentMutationApiController {

    private final ApiSupport api;
    private final CourseSvc courseSvc;
    private final ChapterSvc chapterSvc;
    private final SurveySvc surveySvc;
    private final ProductSvc productSvc;

    public ContentMutationApiController(ApiSupport api, CourseSvc courseSvc, ChapterSvc chapterSvc,
                                        SurveySvc surveySvc, ProductSvc productSvc) {
        this.api = api;
        this.courseSvc = courseSvc;
        this.chapterSvc = chapterSvc;
        this.surveySvc = surveySvc;
        this.productSvc = productSvc;
    }

    @PostMapping(value = "/courses", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createCourse(HttpServletRequest request, @ModelAttribute CourseVO course) {
        api.requirePermission(request, "course/list");
        String error = required(course.getLecname(), "강좌명을 입력하세요.");
        if (error != null) return badRequest(error);
        saveCourseFiles(request, course);
        courseSvc.insertCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @PutMapping(value = "/courses/{sn}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> updateCourse(HttpServletRequest request, @PathVariable int sn,
                                                             @ModelAttribute CourseVO course) {
        api.requirePermission(request, "course/list");
        if (courseSvc.selCourseOne(sn) == null) return notFound("강좌를 찾을 수 없습니다.");
        String error = required(course.getLecname(), "강좌명을 입력하세요.");
        if (error != null) return badRequest(error);
        course.setSn(sn);
        saveCourseFiles(request, course);
        courseSvc.updateCourse(course);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @DeleteMapping("/courses/{sn}")
    public ResponseEntity<Map<String, Object>> deleteCourse(HttpServletRequest request, @PathVariable int sn) {
        api.requirePermission(request, "course/list");
        if (courseSvc.selCourseOne(sn) == null) return notFound("강좌를 찾을 수 없습니다.");
        courseSvc.delCourse(String.valueOf(sn));
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping(value = "/chapters", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createChapter(HttpServletRequest request, @ModelAttribute ChapterVO chapter) {
        api.requirePermission(request, "chapter/list");
        String error = required(chapter.getTitle(), "강의/과제 제목을 입력하세요.");
        if (error != null) return badRequest(error);
        saveChapterFile(request, chapter);
        chapterSvc.insertChapter(chapter);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @PutMapping(value = "/chapters/{idx}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> updateChapter(HttpServletRequest request, @PathVariable int idx,
                                                              @ModelAttribute ChapterVO chapter) {
        api.requirePermission(request, "chapter/list");
        if (chapterSvc.selectChapterOne(idx) == null) return notFound("강의/과제를 찾을 수 없습니다.");
        String error = required(chapter.getTitle(), "강의/과제 제목을 입력하세요.");
        if (error != null) return badRequest(error);
        chapter.setIdx(String.valueOf(idx));
        saveChapterFile(request, chapter);
        chapterSvc.updateChapter(chapter);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @DeleteMapping("/chapters/{idx}")
    public ResponseEntity<Map<String, Object>> deleteChapter(HttpServletRequest request, @PathVariable int idx) {
        api.requirePermission(request, "chapter/list");
        ChapterVO chapter = chapterSvc.selectChapterOne(idx);
        if (chapter == null) return notFound("강의/과제를 찾을 수 없습니다.");
        chapter.setIdx(String.valueOf(idx));
        chapterSvc.deleteChapter(chapter);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping(value = "/tests", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createTest(HttpServletRequest request, @ModelAttribute Survey survey) {
        api.requirePermission(request, "survey/list");
        String error = validateTest(survey);
        if (error != null) return badRequest(error);
        saveTestFiles(request, survey);
        surveySvc.testInsert(survey);
        survey.setTestcode(surveySvc.getMxSN());
        surveySvc.testInsertSub(survey);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true, "testcode", survey.getTestcode()));
    }

    @PutMapping(value = "/tests/{testcode}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> updateTest(HttpServletRequest request, @PathVariable String testcode,
                                                           @ModelAttribute Survey survey) {
        api.requirePermission(request, "survey/list");
        if (!testExists(testcode)) return notFound("시험지를 찾을 수 없습니다.");
        String error = validateTest(survey);
        if (error != null) return badRequest(error);
        survey.setTestcode(testcode);
        saveTestFiles(request, survey);
        surveySvc.updateSurveyByTcode1(survey);
        surveySvc.updateSurveyByTcode2(survey);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @Transactional
    @DeleteMapping("/tests/{testcode}")
    public ResponseEntity<Map<String, Object>> deleteTest(HttpServletRequest request, @PathVariable String testcode) {
        api.requirePermission(request, "survey/list");
        if (!testExists(testcode)) return notFound("시험지를 찾을 수 없습니다.");
        surveySvc.delTestAns(testcode);
        surveySvc.delTestQQQ(testcode);
        surveySvc.delTestORDER1(testcode);
        surveySvc.delTestSub(testcode);
        surveySvc.delTest(testcode);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createProduct(HttpServletRequest request, @ModelAttribute product product) {
        api.requirePermission(request, "product/list");
        String error = required(product.getPrdname(), "교재명을 입력하세요.");
        if (error != null) return badRequest(error);
        saveProductFiles(request, product);
        productSvc.insert(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @PutMapping(value = "/products/{prdcode}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> updateProduct(HttpServletRequest request, @PathVariable String prdcode,
                                                              @ModelAttribute product product) {
        api.requirePermission(request, "product/list");
        if (productSvc.selectBook(prdcode) == null) return notFound("교재를 찾을 수 없습니다.");
        product.setPrdcode(prdcode);
        String error = required(product.getPrdname(), "교재명을 입력하세요.");
        if (error != null) return badRequest(error);
        saveProductFiles(request, product);
        productSvc.updateProduct(product);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @DeleteMapping("/products/{prdcode}")
    public ResponseEntity<Map<String, Object>> deleteProduct(HttpServletRequest request, @PathVariable String prdcode) {
        api.requirePermission(request, "product/list");
        if (productSvc.selectBook(prdcode) == null) return notFound("교재를 찾을 수 없습니다.");
        productSvc.delete(prdcode);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private static void saveCourseFiles(HttpServletRequest request, CourseVO course) {
        FileUtil files = new FileUtil();
        if (present(course.getCosimg1file())) course.setCosimg1(files.saveImgFileCourse(request, course.getCosimg1file(), course.getCosimg1()));
        if (present(course.getCosimg2file())) course.setCosimg2(files.saveImgFileCourse(request, course.getCosimg2file(), course.getCosimg2()));
        if (present(course.getCosimg3file())) course.setCosimg3(files.saveImgFileCourse(request, course.getCosimg3file(), course.getCosimg3()));
        if (present(course.getCosimg4file())) course.setCosimg4(files.saveImgFileCourse(request, course.getCosimg4file(), course.getCosimg4()));
        if (present(course.getCosimg5file())) course.setCosimg5(files.saveImgFileCourse(request, course.getCosimg5file(), course.getCosimg5()));
    }

    private static void saveChapterFile(HttpServletRequest request, ChapterVO chapter) {
        if (present(chapter.getImgfile())) {
            chapter.setUpfile_name(new FileUtil().saveImgFileCourse(request, chapter.getImgfile(), chapter.getUpfile_name()));
        }
    }

    private static void saveTestFiles(HttpServletRequest request, Survey survey) {
        FileUtil files = new FileUtil();
        if (present(survey.getCosimg1file())) survey.setTestimg_r(files.saveImgFilePd(request, survey.getCosimg1file(), survey.getTestimg_r()));
        if (present(survey.getCosimg2file())) survey.setTestimg_l1(files.saveImgFilePd(request, survey.getCosimg2file(), survey.getTestimg_l1()));
    }

    private static void saveProductFiles(HttpServletRequest request, product product) {
        FileUtil files = new FileUtil();
        if (present(product.getCosimg1file())) product.setCosimg1(files.saveImgFilePd(request, product.getCosimg1file(), product.getCosimg1()));
        if (present(product.getCosimg2file())) product.setCosimg2(files.saveImgFilePd(request, product.getCosimg2file(), product.getCosimg2()));
        if (present(product.getCosimg3file())) product.setCosimg3(files.saveImgFilePd(request, product.getCosimg3file(), product.getCosimg3()));
        if (present(product.getCosimg4file())) product.setCosimg4(files.saveImgFilePd(request, product.getCosimg4file(), product.getCosimg4()));
        if (present(product.getCosimg5file())) product.setCosimg5(files.saveImgFilePd(request, product.getCosimg5file(), product.getCosimg5()));
    }

    private boolean testExists(String testcode) {
        return surveySvc.getAllSurveyList().stream().anyMatch(test -> testcode.equals(test.getTestcode()));
    }

    private static boolean present(org.springframework.web.multipart.MultipartFile file) {
        return file != null && !file.isEmpty() && file.getSize() > 10;
    }

    private static String validateTest(Survey survey) {
        String error = required(survey.getTestname(), "시험 제목을 입력하세요.");
        if (error != null) return error;
        error = required(survey.getTitle(), "서브 타이틀을 입력하세요.");
        return error != null ? error : required(survey.getTime(), "시험 시간을 입력하세요.");
    }

    private static String required(String value, String message) {
        return value == null || value.isBlank() ? message : null;
    }

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", "BAD_REQUEST", "message", message));
    }

    private static ResponseEntity<Map<String, Object>> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "NOT_FOUND", "message", message));
    }
}
