package com.khsmart.survey;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.Member1Svc;
import com.ultarischool.chapter.ChapterSvc;
import com.ultarischool.chapter.ChapterVO;
import com.ultarischool.usercode.UsercodeExample;
import com.ultarischool.usercode.UsercodeSvc;
import com.ultarischool.usercode.UsercodeVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

@Controller
public class SurveyCtr {

	@Autowired
	private ChapterSvc chapterSvc;

	@Autowired
	private SurveySvc surveySvc;

	@Autowired
	private UsercodeSvc usercodeSvc;

	@Autowired
	private Member1Svc member1Svc;

	/* 시험 목록 */
	@RequestMapping(value = "/surveyList")
	public String surveyList(HttpServletRequest request, SurveyExample surveyExample, ModelMap modelMap,
			SearchVO searchVO, HttpSession session) {

		//surveySvc.delAdminExamAns();

		surveyExample.pageCalculate(surveySvc.countBySvtype(surveyExample));
		List<Survey> surveyList = surveySvc.getSurveyList(surveyExample);
		modelMap.addAttribute("surveyList", surveyList);
		modelMap.addAttribute("searchVO", surveyExample);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("survey/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "survey/list";

		} else {

			return "common/Permi";
		}

	}

	/* 시험 정보 업데이트 */
	@RequestMapping(value = "/surveySave")
	public String surveySave(HttpServletRequest request, Survey survey) {

		FileUtil fs = new FileUtil();

		if (!survey.getCosimg1file().isEmpty() && (survey.getCosimg1file().getSize() > 10)) {
			survey.setTestimg_r(fs.saveImgFilePd(request, survey.getCosimg1file(), survey.getTestimg_r()));
		}
		if (!survey.getCosimg2file().isEmpty() && (survey.getCosimg2file().getSize() > 10)) {
			survey.setTestimg_l1(fs.saveImgFilePd(request, survey.getCosimg2file(), survey.getTestimg_l1()));
		}

		surveySvc.updateSurveyByTcode1(survey);
		surveySvc.updateSurveyByTcode2(survey);

		return "redirect:surveyList";
	}

	@RequestMapping(value = "/surveyInsert")
	public String surveyInsert(Survey survey) {
		surveySvc.insertSurvey(survey);

		return "redirect:surveyList";
	}

	@RequestMapping(value = "/testInsert")
	public String testInsert(HttpServletRequest request, Survey survey) {
		FileUtil fs = new FileUtil();
		if (!survey.getCosimg1file().isEmpty() && (survey.getCosimg1file().getSize() > 10)) {
			survey.setTestimg_r(fs.saveImgFilePd(request, survey.getCosimg1file(), survey.getTestimg_r()));
		}
		if (!survey.getCosimg2file().isEmpty() && (survey.getCosimg2file().getSize() > 10)) {
			survey.setTestimg_l1(fs.saveImgFilePd(request, survey.getCosimg2file(), survey.getTestimg_l1()));
		}
		surveySvc.testInsert(survey);
		String mxsn = surveySvc.getMxSN();
		survey.setTestcode(mxsn);
		surveySvc.testInsertSub(survey);

		return "redirect:surveyList";
	}

	/* 시험 신규 */
	@RequestMapping(value = "/surveyForm")
	public String surveyForm(ModelMap modelMap, UsercodeExample usercodeExample) {

		usercodeExample.setCode2("TestType");

		List<UsercodeVO> usercodeList = usercodeSvc.selLecCdList2();
		modelMap.addAttribute("usercodeList", usercodeList);

		List<ChapterVO> courseList = chapterSvc.selListCourseHong2();
		modelMap.addAttribute("courseList", courseList);

		return "survey/form";
	}

	/* 시험 수정 */
	@RequestMapping(value = "/surveyRead")
	public String surveyRead(HttpServletRequest request, Survey survey, ModelMap modelMap,
			UsercodeExample usercodeExample) {

		List<ChapterVO> courseList = chapterSvc.selListCourseHong2();
		modelMap.addAttribute("courseList", courseList);

		String idx = request.getParameter("idx");
		survey = surveySvc.getSurvey(Integer.parseInt(idx));

		modelMap.addAttribute("survey", survey);

		usercodeExample.setCode2("TestType");

		List<UsercodeVO> usercodeList = usercodeSvc.selLecCdList2();
		modelMap.addAttribute("usercodeList", usercodeList);

		return "survey/detail";
	}

	/* 시험 삭제 */
	@RequestMapping(value = "/surveyDelete")
	public String surveyDel(HttpServletRequest request) {

		String testcode = request.getParameter("testcode");
		surveySvc.delTestAns(testcode);
		surveySvc.delTestQQQ(testcode);
		surveySvc.delTestORDER1(testcode);
		surveySvc.delTestSub(testcode);
		surveySvc.delTest(testcode);

		return "redirect:surveyList";
	}

}
