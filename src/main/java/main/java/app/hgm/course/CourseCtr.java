package main.java.app.hgm.course;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import main.java.app.hgm.chapter.ChapterVO;
import main.java.app.hgm.product.ProductSvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CourseCtr
{

  @Autowired
  CourseSvc courseSvc;

  @Autowired
  ProductSvc productSvc;

  @RequestMapping({"/lecture/lecList"})
  public String lecList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }
    String catcode = request.getParameter("catcode");
    String orderby = request.getParameter("orderby");
    courseExample.setOderby(orderby);
    courseExample.setUserid(userId);
    courseExample.setCatcode(catcode);
    courseExample.pageCalculate(this.courseSvc.countCourse(courseExample));
    List courseList = this.courseSvc.selectCourse(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "goods/lectureList";
  }

  @RequestMapping({"/affix/list"})
  public String affixList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }
    String catcode = request.getParameter("catcode");
    System.out.println(userId);
    courseExample.setUserid(userId);
    courseExample.setCatcode(catcode);
    courseExample.pageCalculate(this.courseSvc.countCP(courseExample));
    List courseList = this.courseSvc.selectCP(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "goods/affixList";
  }

  @RequestMapping({"/book/list"})
  public String bookList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }
    String catcode = request.getParameter("catcode");
    courseExample.setCatcode(catcode);
    
    courseExample.pageCalculate(this.courseSvc.countBook(courseExample));
    List courseList = this.courseSvc.selectBook(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "goods/booklist";
  }

  @RequestMapping({"/mypage/myReserve"})
  public String MyReserve(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }
    System.out.println(userId);
    courseExample.setUserid(userId);

    courseExample.pageCalculate(this.courseSvc.countMyReserve(courseExample));
    List courseList = this.courseSvc.selectMyReserve(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "mypage/myReserve";
  }

  @RequestMapping({"/mypage/myGoods"})
  public String MyGoods(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }

    courseExample.setUserid(userId);
    courseExample.pageCalculate(this.courseSvc.countMyGoods(courseExample));
    List courseList = this.courseSvc.selectMyGoods(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "mypage/myGoods";
  }

  @RequestMapping({"/mypage/myRoom"})
  public String MyRoom(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }

    courseExample.setUserid(userId);
    courseExample.pageCalculate(this.courseSvc.countMyCourse(courseExample));
    List courseList = this.courseSvc.selectMyCourse(courseExample);

    modelMap.addAttribute("courseList", courseList);
    modelMap.addAttribute("searchVO", courseExample);

    return "mypage/myRoom";
  }

  @RequestMapping({"/mypage/myLecture"})
  public String MyLecture(HttpServletRequest request, CourseExample courseExample, ChapterVO chapterVO, ModelMap modelMap, HttpSession session)
  {
    String userId = "";
    if (request.getSession().getAttribute("USERID") != null) {
      userId = (String)request.getSession().getAttribute("USERID");
    }
    String leccode = request.getParameter("leccode");
    courseExample.setUserid(userId);
    courseExample.setCode2(leccode);
    chapterVO.setLeccode(leccode);
    chapterVO.setUserid(userId);
    CourseVO courseInfo = this.courseSvc.selectCourceInfo(courseExample);
    List chapterVOList = this.courseSvc.selMyChapterList(chapterVO);
    modelMap.addAttribute("clist", chapterVOList);
    modelMap.addAttribute("lecinfo", courseInfo);
    modelMap.addAttribute("searchVO", courseExample);
    return "mypage/myLecture";
  }

	@RequestMapping({ "/mypage/myTest" })
	public String MyTest(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			HttpSession session) {
		String userId = "";
		if (request.getSession().getAttribute("USERID") != null) {
			userId = (String) request.getSession().getAttribute("USERID");
		}

		try {
			courseSvc.insTestReq2(userId);
		} catch (Exception e) {
		}

		courseExample.setUserid(userId);

		List courseList = this.courseSvc.selectMyTest2(courseExample);

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("searchVO", courseExample);

		return "mypage/myTest";
	}
}
