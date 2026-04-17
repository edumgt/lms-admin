package main.java.app.hgm.survey;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class SurveyCtr {
	@Autowired
	private SurveySvc surveySvc;

	@RequestMapping({ "/surveyList" })
	public String surveyList(HttpServletRequest request, SurveyExample surveyExample, ModelMap modelMap) {
		surveyExample.pageCalculate(this.surveySvc.countBySvtype(surveyExample));
		List<Survey> surveyList = this.surveySvc.getSurveyList(surveyExample);
		modelMap.addAttribute("surveyList", surveyList);
		modelMap.addAttribute("searchVO", surveyExample);
		return "survey/list";
	}

	@RequestMapping({ "/surveyRead" })
	public String surveyRead(HttpServletRequest request, Survey survey, ModelMap modelMap) {
		String idx = request.getParameter("idx");
		survey = this.surveySvc.getSurvey(Integer.valueOf(Integer.parseInt(idx)));
		modelMap.addAttribute("survey", survey);
		return "survey/detail";
	}

	@RequestMapping(value = { "/surveySave" }, method = { RequestMethod.POST })
	public String surveySave(Survey survey) {
		this.surveySvc.updateSurveyBySn(survey);
		return "redirect:surveyList";
	}

	@RequestMapping(value = { "/surveyInsert" }, method = { RequestMethod.POST })
	public String surveyInsert(Survey survey) {
		this.surveySvc.insertSurvey(survey);
		return "redirect:surveyList";
	}

	@RequestMapping(value = { "/surveyDelete" }, method = { RequestMethod.GET, RequestMethod.POST })
	public String surveyDel(HttpServletRequest request) {
		String sn = request.getParameter("sn");
		this.surveySvc.deleteSurvey(Integer.valueOf(Integer.parseInt(sn)));
		return "redirect:surveyList";
	}

	@RequestMapping({ "/test/list" })
	public String testList(HttpServletRequest request, SurveyExample surveyExample, ModelMap modelMap,
			HttpSession session) {
		String userId = "";
		if (request.getSession().getAttribute("USERID") != null) {
			userId = (String) request.getSession().getAttribute("USERID");
		}
		String catcode = request.getParameter("catcode");
		surveyExample.setCatcode(catcode);
		surveyExample.pageCalculate(this.surveySvc.countTest(surveyExample));
		List<Survey> testList = this.surveySvc.selectTest(surveyExample);
		modelMap.addAttribute("testList", testList);
		modelMap.addAttribute("searchVO", surveyExample);
		modelMap.addAttribute("userId", userId);
		return "goods/testList";
	}
}
