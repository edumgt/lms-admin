package com.ultarischool.course;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.khsmart.kr.Member1Svc;
import com.ultarischool.chapter.ChapterExample;
import com.ultarischool.chapter.ChapterSvc;
import com.ultarischool.chapter.ChapterVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

@Controller
public class CourseCtr {
	@Autowired
	CourseSvc courseSvc;

	@Autowired
	ChapterSvc chapterSvc;

	@Autowired
	private Member1Svc member1Svc;

	@RequestMapping(value = "/vwpopupuser")
	public String vwstpopup(CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		return "course/vwpopupuser";
	}

	@RequestMapping(value = "/courseSave")
	public String courseSave(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		FileUtil fs = new FileUtil();

		if (!cvo.getCosimg1file().isEmpty() && (cvo.getCosimg1file().getSize() > 10)) {
			cvo.setCosimg1(fs.saveImgFileCourse(request, cvo.getCosimg1file(), cvo.getCosimg1()));
		}
		if (!cvo.getCosimg2file().isEmpty() && (cvo.getCosimg2file().getSize() > 10)) {
			cvo.setCosimg2(fs.saveImgFileCourse(request, cvo.getCosimg2file(), cvo.getCosimg2()));
		}
		if (!cvo.getCosimg3file().isEmpty() && (cvo.getCosimg3file().getSize() > 10)) {
			cvo.setCosimg3(fs.saveImgFileCourse(request, cvo.getCosimg3file(), cvo.getCosimg3()));
		}
		if (!cvo.getCosimg4file().isEmpty() && (cvo.getCosimg4file().getSize() > 10)) {
			cvo.setCosimg4(fs.saveImgFileCourse(request, cvo.getCosimg4file(), cvo.getCosimg4()));
		}

		if (!cvo.getCosimg5file().isEmpty() && (cvo.getCosimg5file().getSize() > 10)) {
			cvo.setCosimg5(fs.saveImgFileCourse(request, cvo.getCosimg5file(), cvo.getCosimg5()));
		}

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		if ("0".equals(sn)) {
			courseSvc.insertCourse(cvo);
		} else {

			courseSvc.updateCourse(cvo);
		}

		return "redirect:courseList";

	}

	@RequestMapping(value = "/csDelHj")
	public String csDelHj(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		courseSvc.delCourse(sn);

		return "redirect:courseList";
	}

	/* 강좌 상세 */
	@RequestMapping(value = "/courseRead")
	public String courseRead(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		cvo = courseSvc.selCourseOne(Integer.parseInt(sn));
		cvo.setSn(Integer.parseInt(sn));

		modelMap.addAttribute("cvo", cvo);

		List<CourseVO> selctype = courseSvc.selCodeType();
		modelMap.addAttribute("selctype", selctype);

		List<CourseVO> selctt111 = courseSvc.selCTT110();
		modelMap.addAttribute("selctt111", selctt111);

		List<CourseVO> seletc = courseSvc.selETC();
		modelMap.addAttribute("seletc", seletc);

		List<CourseVO> sbk = courseSvc.selBK();
		modelMap.addAttribute("sbk", sbk);

		return "course/courseForm";
	}

	/* 강좌 정보 입력 */
	@RequestMapping(value = "/courseForm")
	public String courseForm(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		String typecode = "";
		if (request.getParameter("typecode") != null) {
			typecode = request.getParameter("typecode");
		}
		modelMap.addAttribute("typecode", typecode);

		List<CourseVO> selctype = courseSvc.selCodeType();

		List<CourseVO> selctt111 = courseSvc.selCTT110();
		modelMap.addAttribute("selctt111", selctt111);

		modelMap.addAttribute("selctype", selctype);

		List<CourseVO> seletc = courseSvc.selETC();

		modelMap.addAttribute("seletc", seletc);

		cvo.setSn(0);

		modelMap.addAttribute("cvo", cvo);

		List<CourseVO> sbk = courseSvc.selBK();
		modelMap.addAttribute("sbk", sbk);

		return "course/courseForm";
	}

	/* 강좌 목록 */
	@RequestMapping(value = "/courseList")
	public String CourseListMain(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			SearchVO searchVO, HttpSession session) {

		String orderKeyword = "";
		if (request.getParameter("orderKeyword") != null) {
			orderKeyword = request.getParameter("orderKeyword");
		}
		courseExample.setOrderKeyword(orderKeyword);

		String typecode = "";
		if (request.getParameter("typecode") != null) {
			typecode = request.getParameter("typecode");
		}
		courseExample.setTypecode(typecode);

		List<CourseVO> seletc = courseSvc.selETC();
		modelMap.addAttribute("seletc", seletc);

		List<CourseVO> selctype = courseSvc.selCodeType();
		modelMap.addAttribute("selctype", selctype);

		courseExample.pageCalculate(courseSvc.countAllCourseHtt(courseExample));
		List<CourseVO> courseList = courseSvc.selectAllCourseHtt(courseExample);

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("searchVO", courseExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("course/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "course/list";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/courseExcel")
	public String courseExcel2(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap) {

		List<CourseVO> listview = courseSvc.selectAllCourse(courseExample);

		modelMap.addAttribute("listview", listview);

		return "course/excel";
	}

	@RequestMapping(value = "/PackCosForm")
	public String PackCosForm(HttpServletRequest request, ChapterExample example, ModelMap modelMap, CourseVO cvo) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		CourseVO packinfo = courseSvc.selPackTitle(Integer.parseInt(code2));
		modelMap.addAttribute("packinfo", packinfo);

		List<CourseVO> courseList = courseSvc.selectAllCourseForPck();

		modelMap.addAttribute("courseList", courseList);

		cvo.setSn(0);

		modelMap.addAttribute("cvo", cvo);

		return "course/pckForm";
	}

	@RequestMapping(value = "/PackCosDel")
	public String PackCosDel(HttpServletRequest request, ChapterExample example, ModelMap modelMap, CourseVO cvo) {

		String pkgcosn = "0";
		if (request.getParameter("pkgcosn") != null) {
			pkgcosn = request.getParameter("pkgcosn");

		}

		courseSvc.delPckCsOne(Integer.parseInt(pkgcosn));

		return "common/dummy";

	}

	@RequestMapping(value = "/PackCosList")
	public String PackCosList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		courseExample.setPkgid(code2);

		List<CourseVO> pkgList = courseSvc.selListPkg();

		modelMap.addAttribute("pkgList", pkgList);

		courseExample.pageCalculate(courseSvc.countAllCoursePkg(courseExample));
		List<CourseVO> courseList = courseSvc.selectAllCoursePkg(courseExample);

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("searchVO", courseExample);

		return "course/pkgcoslist";
	}

	/* 취소 내역 */
	@RequestMapping(value = "/CosExUserList")
	public String ExCosUserList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		courseExample.setCode2(code2);

		List<ChapterVO> courseList = chapterSvc.selListCourseHong();

		modelMap.addAttribute("courseList", courseList);
		courseExample.pageCalculate(courseSvc.countAllExCourseUser(courseExample));

		List<CourseVO> courseserList = courseSvc.selectAllExCourseUser(courseExample);

		modelMap.addAttribute("courseserList", courseserList);
		modelMap.addAttribute("searchVO", courseExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("excourse/list2");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "excourse/list2";

		} else {

			return "common/Permi";
		}

	}

	/* 수강신청내역 */
	@RequestMapping(value = "/CosUserList")
	public String CosUserList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		String code2 = "";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String username = "";
		if (request.getParameter("username") != null) {
			username = request.getParameter("username");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		String ttname = "";
		if (request.getParameter("ttname") != null) {
			ttname = request.getParameter("ttname");

		}

		courseExample.setCode2(code2);
		courseExample.setUserid(userid);
		courseExample.setUsername(username);
		courseExample.setTtname(ttname);

		List<ChapterVO> courseList = chapterSvc.selListCourseHong();
		List<ChapterVO> courseList2 = chapterSvc.selListExam();

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("courseList2", courseList2);

		courseExample.pageCalculate(courseSvc.countAllCourseUser(courseExample));
		List<CourseVO> courseserList = courseSvc.selectAllCourseUser(courseExample);

		modelMap.addAttribute("courseserList", courseserList);
		modelMap.addAttribute("searchVO", courseExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("course/list2");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "course/list2";

		} else {

			return "common/Permi";
		}

	}

	/* 시험 결제 내역 */
	@RequestMapping(value = "/ExamUserList")
	public String ExamUserList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String username = "";
		if (request.getParameter("username") != null) {
			username = request.getParameter("username");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		String ttname = "";
		if (request.getParameter("ttname") != null) {
			ttname = request.getParameter("ttname");

		}

		courseExample.setCode2(code2);
		courseExample.setUserid(userid);
		courseExample.setUsername(username);
		courseExample.setTtname(ttname);

		List<ChapterVO> courseList = chapterSvc.selListExam();
		modelMap.addAttribute("courseList", courseList);

		courseExample.pageCalculate(courseSvc.countAllExamUser(courseExample));
		List<CourseVO> courseserList = courseSvc.selectAllExamUser(courseExample);

		modelMap.addAttribute("courseserList", courseserList);
		modelMap.addAttribute("searchVO", courseExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("course/list4");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "course/list4";

		} else {

			return "common/Permi";
		}

	}

	/* 교재구매 결제 내역 */
	@RequestMapping(value = "/BookUserList")
	public String BookUserList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String username = "";
		if (request.getParameter("username") != null) {
			username = request.getParameter("username");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		String ttname = "";
		if (request.getParameter("ttname") != null) {
			ttname = request.getParameter("ttname");

		}

		courseExample.setCode2(code2);
		courseExample.setUserid(userid);
		courseExample.setUsername(username);
		courseExample.setTtname(ttname);

		List<ChapterVO> courseList = chapterSvc.selListBook();
		modelMap.addAttribute("courseList", courseList);

		courseExample.pageCalculate(courseSvc.countAllBookUser(courseExample));
		List<CourseVO> courseserList = courseSvc.selectAllBookUser(courseExample);

		modelMap.addAttribute("courseserList", courseserList);
		modelMap.addAttribute("searchVO", courseExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("course/list5");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "course/list5";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/deleteCosUser")
	public String deleteCosUser(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo, RedirectAttributes redirectAttributes) {

		courseSvc.insExCosuser(cvo);

		String userid = "";
		String courseid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");
		}
		if (request.getParameter("courseid") != null) {
			courseid = request.getParameter("courseid");
		}

		cvo.setMemid(userid);
		cvo.setLeccode(courseid);
		courseSvc.deleteCosUser(cvo);

		return "redirect:CosExUserList";
	}

	/* 시험 취소 */
	@RequestMapping(value = "/deleteExamUser")
	public String deleteExamUser(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo, RedirectAttributes redirectAttributes) {

		String userid = "";
		String courseid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");
		}
		if (request.getParameter("courseid") != null) {
			courseid = request.getParameter("courseid");
		}

		courseSvc.insExCosuser2(cvo);

		cvo.setMemid(userid);
		cvo.setLeccode(courseid);
		courseSvc.deleteExamUser(cvo);

		return "redirect:ExamUserList";
	}
	
	/* 교재 취소 */
	@RequestMapping(value = "/deleteBookUser")
	public String deleteBookUser(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo, RedirectAttributes redirectAttributes) {

		String userid = "";
		String courseid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");
		}
		if (request.getParameter("courseid") != null) {
			courseid = request.getParameter("courseid");
		}

		courseSvc.insExCosuser2(cvo);

		cvo.setMemid(userid);
		cvo.setLeccode(courseid);
		courseSvc.deleteBookUser(cvo);

		return "redirect:BookUserList";
	}

	/* 강의 신청자 엑셀 */
	@RequestMapping(value = "/cosuserExcel")
	public String cosuserExcel(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap) {

		List<CourseVO> courseserList = courseSvc.selectAllCourseUser2();
		modelMap.addAttribute("courseserList", courseserList);
		return "course/excel2";
	}

	/* 시험 신청자 엑셀 */
	@RequestMapping(value = "/examuserExcel")
	public String examuserExcel(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap) {

		List<CourseVO> courseserList = courseSvc.selectAllExamUser2();
		modelMap.addAttribute("courseserList", courseserList);
		return "course/excel4";
	}

	@RequestMapping(value = "/RateUserList")
	public String RateUserList(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String username = "";
		if (request.getParameter("username") != null) {
			username = request.getParameter("username");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		String ttname = "";
		if (request.getParameter("ttname") != null) {
			ttname = request.getParameter("ttname");

		}

		String suryo = "";
		if (request.getParameter("suryo") != null) {
			suryo = request.getParameter("suryo");

		}

		courseExample.setCode2(code2);
		courseExample.setUserid(userid);
		courseExample.setUsername(username);
		courseExample.setTtname(ttname);
		courseExample.setSuryo(suryo);

		List<ChapterVO> courseList2 = chapterSvc.selListCourse();

		modelMap.addAttribute("courseList2", courseList2);

		List<CourseVO> courseList = courseSvc.selectAllRateUser(courseExample);

		courseExample.pageCalculate(courseSvc.countAllRateUser(courseExample));

		modelMap.addAttribute("listview", courseList);
		modelMap.addAttribute("searchVO", courseExample);

		return "course/rate";
	}

	@RequestMapping(value = "/PackageForm")
	public String PackageForm(CourseExample courseExample, ModelMap modelMap, CourseVO cvo) {

		List<CourseVO> seltag1 = courseSvc.selTaG();

		List<CourseVO> seltag2 = courseSvc.selTaG();

		List<CourseVO> seltag3 = courseSvc.selTaG();

		modelMap.addAttribute("seltag1", seltag1);
		modelMap.addAttribute("seltag2", seltag2);
		modelMap.addAttribute("seltag3", seltag3);

		cvo.setSn(0);

		modelMap.addAttribute("cvo", cvo);

		return "course/pkgForm";
	}

	@RequestMapping(value = "/CosUserForm")
	public String CosUserForm(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		List<ChapterVO> courseList = chapterSvc.selListCourse();

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("code2", code2);

		return "course/CosUserForm";
	}

	/* 시험 신청 대행 폼 */
	@RequestMapping(value = "/ExamUserForm")
	public String ExamUserForm(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		List<ChapterVO> courseList = chapterSvc.selListExam();

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("code2", code2);

		return "course/ExamUserForm";
	}

	/* 교재 신청 폼 */
	@RequestMapping(value = "/BookUserForm")
	public String BookUserForm(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		List<ChapterVO> courseList = chapterSvc.selListBook();

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("code2", code2);

		return "course/BookUserForm";
	}

	/* 관리자 수강 신청 대행 */
	@RequestMapping(value = "/CosUserSave")
	public String CosUserSave(CourseExample courseExample, ModelMap modelMap, CourseVO cvo,
			RedirectAttributes redirect) {

		int selCosUser = 0;
		selCosUser = courseSvc.selCosUserAdminLecAtt(cvo);

		if (selCosUser < 1) {
			courseSvc.insCosUserAdminLecAtt(cvo);
		}

		redirect.addAttribute("code2", cvo.getCourseid());

		return "redirect:CosUserList";
	}

	/* 관리자 시험 신청 대행 */
	@RequestMapping(value = "/ExamUserSave")
	public String ExamUserSave(CourseExample courseExample, ModelMap modelMap, CourseVO cvo,
			RedirectAttributes redirect) {

		int selCosUser = 0;
		selCosUser = courseSvc.selExamUserAdmin(cvo);

		if (selCosUser < 1) {
			courseSvc.insExamUserAdmin(cvo);
		}

		redirect.addAttribute("code2", cvo.getCourseid());

		return "redirect:ExamUserList";
	}

	/* 관리자 교재 신청 대행 */
	@RequestMapping(value = "/BookUserSave")
	public String BookUserSave(CourseExample courseExample, ModelMap modelMap, CourseVO cvo,
			RedirectAttributes redirect) {

		int selCosUser = 0;
		selCosUser = courseSvc.selBookUserAdmin(cvo);

		if (selCosUser < 1) {
			courseSvc.insBookUserAdmin(cvo);
		}

		redirect.addAttribute("code2", cvo.getCourseid());

		return "redirect:BookUserList";
	}

	@RequestMapping(value = "/courseDelete")
	public String courseDelete(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		courseSvc.courseDelete(cvo);

		return "redirect:courseList";
	}

	@RequestMapping(value = "/PackageRead")
	public String PackageRead(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		cvo = courseSvc.selPackageOne(Integer.parseInt(sn));
		cvo.setSn(Integer.parseInt(sn));

		modelMap.addAttribute("cvo", cvo);

		return "course/pkgForm";
	}

	@RequestMapping(value = "/PackageList")
	public String PackageList(CourseExample courseExample, ModelMap modelMap) {

		courseExample.pageCalculate(courseSvc.countAllPackage(courseExample));
		List<CourseVO> courseList = courseSvc.selectAllPackage(courseExample);

		modelMap.addAttribute("courseList", courseList);
		modelMap.addAttribute("searchVO", courseExample);

		return "course/pkglist";
	}

	@RequestMapping(value = "/packageDelete")
	public String packageDelete(HttpServletRequest request, CourseExample courseExample, ModelMap modelMap,
			CourseVO cvo) {

		courseSvc.packageDelete(cvo);

		return "redirect:PackageList";
	}

}
