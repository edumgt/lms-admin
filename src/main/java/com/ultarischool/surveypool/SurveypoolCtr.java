package com.ultarischool.surveypool;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.khsmart.kr.KhqsSvc;
import com.khsmart.kr.KhqsVo;
import com.khsmart.kr.Member1Svc;
import com.khsmart.survey.Survey;
import com.khsmart.survey.SurveySvc;

import com.ultarischool.usercode.UsercodeExample;
import com.ultarischool.usercode.UsercodeSvc;
import com.ultarischool.usercode.UsercodeVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

@Controller
public class SurveypoolCtr {

	@Autowired
	private SurveypoolSvc surveypoolSvc;

	@Autowired
	private SurveySvc surveySvc;

	@Autowired
	private UsercodeSvc usercodeSvc;
	@Autowired
	private Member1Svc member1Svc;

	@Autowired
	private KhqsSvc khqsSvc;

	@RequestMapping(value = "/prev")
	public String prev(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		String svyno = request.getParameter("svyno");
		modelMap.addAttribute("svyno", svyno);

		String uuid = request.getParameter("uuid");
		modelMap.addAttribute("uuid", uuid);

		example.setIsvyno(Integer.parseInt(svyno));
		example.setUuid(uuid);

		int count = 0;
		count = surveypoolSvc.getSvynoUuid(example);

		if (count > 0) {
			uuid = UUID.randomUUID().toString().replace("-", "");
			modelMap.addAttribute("uuid", uuid);
		}

		modelMap.addAttribute("count", count);

		return "prev/main";
	}

	@RequestMapping(value = "/surveypoolList")
	public String surveypoolList(HttpServletRequest request, SearchVO searchVO, HttpSession session,
			surveypoolExample example, ModelMap modelMap) {

		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

			String[] arr = svyno.split("_");

			example.setSvyno(arr[0]);
			example.setIdx(arr[1]);

		}

		List<Survey> surveyList = surveySvc.getAllSurveyList();

		example.pageCalculate(surveypoolSvc.countByExample(example));

		List<?> listview = surveypoolSvc.selectQstn(example);

		modelMap.addAttribute("surveyList", surveyList);
		modelMap.addAttribute("listview", listview);

		example.setKey(svyno);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("surveypool/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "surveypool/list";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/examhj")
	public String surveypoolList2(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		String settime = "";
		if (request.getParameter("settime") != null) {
			settime = request.getParameter("settime");

		}

		example.setIdx(idx);
		example.setSvyno(svyno);

		example.pageCalculate(surveypoolSvc.countByExample(example));

		List<?> listview = surveypoolSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);
		modelMap.addAttribute("settime", settime);

		return "surveypool/list2";
	}

	@RequestMapping(value = "/mexamhj")
	public String msurveypoolList2(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		String settime = "";
		if (request.getParameter("settime") != null) {
			settime = request.getParameter("settime");

		}

		example.setIdx(idx);
		example.setSvyno(svyno);

		example.pageCalculate(surveypoolSvc.countByExample(example));

		List<?> listview = surveypoolSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);
		modelMap.addAttribute("settime", settime);

		return "surveypool/mlist2";
	}

	@RequestMapping(value = "/mexamhj1")
	public String msurveypoolList21(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		String settime = "";
		if (request.getParameter("settime") != null) {
			settime = request.getParameter("settime");

		}

		example.setIdx(idx);
		example.setSvyno(svyno);

		example.pageCalculate(surveypoolSvc.countByExample(example));

		List<?> listview = surveypoolSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);
		modelMap.addAttribute("settime", settime);

		return "surveypool/mlist21";
	}

	@RequestMapping(value = "/examresulthj")
	public String examresulthj(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		String settime = "";
		if (request.getParameter("settime") != null) {
			settime = request.getParameter("settime");

		}

		example.setIdx(idx);
		example.setSvyno(svyno);
		example.setUserid(userid);

		List<?> listview = surveypoolSvc.selectByExamplers(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);
		modelMap.addAttribute("settime", settime);

		return "surveypool/resultlist2";
	}

	@RequestMapping(value = "/mexamresulthj")
	public String mexamresulthj(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		String settime = "";
		if (request.getParameter("settime") != null) {
			settime = request.getParameter("settime");

		}

		example.setIdx(idx);
		example.setSvyno(svyno);
		example.setUserid(userid);

		List<?> listview = surveypoolSvc.selectByExamplers(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);
		modelMap.addAttribute("settime", settime);

		return "surveypool/mresultlist2";
	}

	/* 시험 연결 팝업 창 */
	@RequestMapping(value = "/examhj2")
	public String examhj2(HttpServletRequest request, surveypoolExample example, ModelMap modelMap,HttpSession session) {
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}
		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}
		example.setSvyno(svyno);
		example.setIdx(idx);
		example.setUserid(userid);
		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);

		
		KhqsVo kvo = new KhqsVo();
		kvo.setTestcode(svyno);
		kvo.setUsersessionid(userid);
		
		System.out.println(" svyno -- " + svyno);
		
		String mxcnt = "0";
		if (khqsSvc.selMxTestQs(svyno) != null) {
			mxcnt = khqsSvc.selMxTestQs(svyno);
		}
		
		System.out.println(" mxcnt -- " + mxcnt);
		
		String umxcnt = "0";
		if (khqsSvc.selMxTestUserQs(kvo) != null) {
			umxcnt = khqsSvc.selMxTestUserQs(kvo);
		}
		
		String msg = "";
		if (!mxcnt.equals(umxcnt)) {
			khqsSvc.delTestUserQs(kvo);
			msg = "";
			session.setAttribute("EXAMUSERYN", "NO");
		} else {
			msg = "이미 답안을 제출하였습니다.";
			session.setAttribute("EXAMUSERYN", "YES");
			
		}
		modelMap.addAttribute("msg", msg);

		com.ultarischool.surveypool.surveypool svp = new com.ultarischool.surveypool.surveypool();
		svp.setTestcode(svyno);
		svp.setIdx(idx);

		String settime = "";
		settime = surveypoolSvc.getTimeTestMn(svp);
		modelMap.addAttribute("settime", settime);

		String testicon = "";
		testicon = surveypoolSvc.getExamType(svp);
		modelMap.addAttribute("testicon", testicon);

		String examyn = "";
		examyn = surveypoolSvc.getExamyn(example);
		modelMap.addAttribute("examyn", examyn);
		return "surveypool/examhj2";
	}

	@RequestMapping(value = "/mexamhj2")
	public String mexamhj2(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		example.setSvyno(svyno);
		example.setIdx(idx);
		example.setUserid(userid);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);

		com.ultarischool.surveypool.surveypool svp = new com.ultarischool.surveypool.surveypool();
		svp.setTestcode(svyno);
		svp.setIdx(idx);
		String settime = "";
		settime = surveypoolSvc.getTimeTestMn(svp);

		modelMap.addAttribute("settime", settime);

		String examyn = "";
		examyn = surveypoolSvc.getExamyn(example);
		modelMap.addAttribute("examyn", examyn);

		return "surveypool/mexamhj2";
	}

	@RequestMapping(value = "/mexamhj3")
	public String mexamhj3(HttpServletRequest request, surveypoolExample example, ModelMap modelMap) {

		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}
		String idx = "";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		example.setSvyno(svyno);
		example.setIdx(idx);
		example.setUserid(userid);

		modelMap.addAttribute("svyno", svyno);
		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("userid", userid);

		com.ultarischool.surveypool.surveypool svp = new com.ultarischool.surveypool.surveypool();
		svp.setTestcode(svyno);
		svp.setIdx(idx);
		String settime = "";
		settime = surveypoolSvc.getTimeTestMn(svp);

		modelMap.addAttribute("settime", settime);

		String examyn = "";
		examyn = surveypoolSvc.getExamyn(example);
		modelMap.addAttribute("examyn", examyn);

		return "surveypool/mexamhj3";
	}

	@RequestMapping(value = "/edmsaveexam")
	public String edmsaveexam(HttpServletRequest request, surveypoolExample example, ModelMap modelMap,

			HttpSession session) {

		String edumgtsolutionanshidden = "";
		if (request.getParameter("edumgtsolutionanshidden") != null) {
			edumgtsolutionanshidden = request.getParameter("edumgtsolutionanshidden");

		}

		String qsn = "";
		if (request.getParameter("qsn") != null) {
			qsn = request.getParameter("qsn");

		}

		String jumsu = "";
		if (request.getParameter("jumsu") != null) {
			jumsu = request.getParameter("jumsu");

		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");

		}

		String usersessionid = "";
		usersessionid = (String) session.getAttribute("EXAMUSERID");

		String examno = "";
		if (request.getParameter("examno") != null) {
			examno = request.getParameter("examno");

		}

		example.setEdumgtsolutionanshidden(edumgtsolutionanshidden);

		if (userid.equals("")) {
			example.setUsersessionid(usersessionid);
		} else {
			example.setUsersessionid(userid);
		}

		example.setExamno(examno);
		example.setJumsu(jumsu);
		example.setQsn(qsn);

		System.out.println(example.getUserid());
		System.out.println(example.getExamno());
		System.out.println(example.getQsn());
		System.out.println(example.getJumsu());

		surveypool svp = new surveypool();

		svp.setUsersessionid(example.getUsersessionid());
		svp.setQsn(qsn);
		svp.setExamno(examno);

		String qsnyn = "";
		if (surveypoolSvc.getEdmExamKh(svp) != null) {
			qsnyn = surveypoolSvc.getEdmExamKh(svp);
		}

		if (qsnyn.equals("")) {
			surveypoolSvc.insertEdmExamKh(example);
		}

		modelMap.addAttribute("edumgtsolutionanshidden", edumgtsolutionanshidden);

		return "common/dummy3";
	}

	@RequestMapping(value = "/surveypoolForm")
	public String surveypoolForm(HttpServletRequest request, surveypool surveypool, Survey survey, ModelMap modelMap) {
		List<Survey> surveyList = surveySvc.getAllSurveyList();

		modelMap.addAttribute("surveyList", surveyList);

		return "surveypool/form";
	}

	@RequestMapping(value = "/surveypoolAdd", method = RequestMethod.POST)
	public String surveypoolAdd(surveypool surveypool, RedirectAttributes redirectAttributes) {

		surveypoolSvc.insertSvypool(surveypool);

		redirectAttributes.addAttribute("svyno", surveypool.getSvyno());
		return "redirect:surveypoolList";

	}

	@RequestMapping(value = "/surveypoolSave", method = RequestMethod.POST)
	public String surveypoolSave(surveypool surveypool, RedirectAttributes redirectAttributes) {
		surveypoolSvc.updateBySn(surveypool);

		redirectAttributes.addAttribute("svyno", surveypool.getSvyno());

		return "redirect:surveypoolList";
	}

	/* 문항 저장 */
	@RequestMapping(value = "/qstnSaveHjj", method = RequestMethod.POST)
	public String qstnSaveHjj(HttpServletRequest request, surveypool cvo, RedirectAttributes redirectAttributes) {

		FileUtil fs = new FileUtil();

		if (!cvo.getTitlefile().isEmpty() && (cvo.getTitlefile().getSize() > 10)) {
			cvo.setTitle(fs.saveImgFileQstn(request, cvo.getTitlefile(), cvo.getTitle()));
		}

		if (!cvo.getImgfile().isEmpty() && (cvo.getImgfile().getSize() > 10)) {
			cvo.setUpfile_name(fs.saveImgFileQstn(request, cvo.getImgfile(), cvo.getUpfile_name()));
		}

		String keys[] = null;
		String vals[] = null;

		if (request.getParameterValues("keys") != null) {
			System.out.println(request.getParameterValues("keys"));
			keys = request.getParameterValues("keys");
		}

		if (request.getParameterValues("vals") != null) {
			System.out.println(request.getParameterValues("vals"));
			vals = request.getParameterValues("vals");
		}

		String content = "";
		for (int i = 0; i < keys.length; i++) {

			content += "{ \"" + keys[i] + "\":\"" + vals[i] + "\" } , ";

			System.out.println(content);

		}

		content += "{end:\"200\"}";

		cvo.setContent(content);

		if (cvo.getIdx().equals("")) {
			surveypoolSvc.insQstnHJ(cvo);

		} else {

			if (!cvo.getTitlefile().isEmpty() && (cvo.getTitlefile().getSize() > 10)) {
				cvo.setTitle(fs.saveImgFileQstn(request, cvo.getTitlefile(), cvo.getTitle()));
				surveypoolSvc.upQstnHJ(cvo);
			} else {
				surveypoolSvc.upQstnHJ2(cvo);
			}

		}

		return "redirect:surveypoolList";
	}

	@RequestMapping(value = "/qstnDel", method = RequestMethod.POST)
	public String qstnDel(HttpServletRequest request, surveypool cvo, RedirectAttributes redirectAttributes) {

		surveypoolSvc.delQstnHJ(cvo);

		return "redirect:surveypoolList";
	}

	@RequestMapping(value = "/surveypoolRead")
	public String surveypoolRead(HttpServletRequest request, surveypool surveypool, Survey survey, ModelMap modelMap) {

		UsercodeExample usercodeExample = new UsercodeExample();
		usercodeExample.setCode2("설문");

		List<UsercodeVO> usercodeList = usercodeSvc.getUsercodeListByCode2(usercodeExample);

		String sn = request.getParameter("sn");
		surveypool = surveypoolSvc.selectByPrimaryKey(Integer.parseInt(sn));
		survey = surveySvc.getSurvey(Integer.parseInt(surveypool.getSvyno()));

		ArrayList<SurveyBogi> tempList = new ArrayList<>();
		ArrayList<SurveyBogi> bogiList = new ArrayList<>();

		try {
			Class<?> surveypoolClass = Class.forName("com.ultarischool.surveypool.surveypool");
			Method methods[] = surveypoolClass.getDeclaredMethods();

			for (int i = 0; i < methods.length; i++) {
				String findMethod = methods[i].getName();

				for (int j = 0; j < 20; j++) {
					int index = j + 1;
					if (findMethod.equals("getBogi" + index)) {
						if (methods[i].invoke(surveypool) != null) {
							SurveyBogi surveyBogi = new SurveyBogi();
							String bogi = (String) methods[i].invoke(surveypool);

							surveyBogi.setIndex(index);
							surveyBogi.setBogi(bogi);

							for (int k = 0; k < methods.length; k++) {

								if (methods[k].getName().equals("getBogi" + index + "type")) {
									String bogiType = (String) methods[k].invoke(surveypool);

									surveyBogi.setBogiType(bogiType);

									tempList.add(surveyBogi);

									continue;
								}
							}
						}
					}
				}
			}

			for (int i = 0; i < tempList.size(); i++) {
				for (int j = 0; j < tempList.size(); j++) {
					if (i == tempList.get(j).getIndex() - 1) {
						bogiList.add(tempList.get(j));
					}
				}
			}

			System.out.println(bogiList);

		} catch (ClassNotFoundException e) {
			System.out.println("클래스를 찾을 수 없습니다.");
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		modelMap.addAttribute("survey", survey);
		modelMap.addAttribute("surveypool", surveypool);
		modelMap.addAttribute("bogiList", bogiList);
		modelMap.addAttribute("usercodeList", usercodeList);

		return "surveypool/detail";
	}

	@RequestMapping(value = "/qstnRead")
	public String qstnRead(HttpServletRequest request, surveypool surveypool, Survey survey, ModelMap modelMap) {

		String svyno = "";
		svyno = request.getParameter("svyno");

		String testcode = svyno.split("_")[0];
		String subidx = svyno.split("_")[1];

		modelMap.addAttribute("testcode", testcode);
		modelMap.addAttribute("subidx", subidx);

		String idx = request.getParameter("idx");
		surveypool = surveypoolSvc.qstnRead(Integer.parseInt(idx));

		List<UsercodeVO> code2List = usercodeSvc.selRadarCode();
		modelMap.addAttribute("code2List", code2List);

		modelMap.addAttribute("surveypool", surveypool);
		return "surveypool/detail2";
	}

	@RequestMapping(value = "/qstnForm")
	public String qstnForm(HttpServletRequest request, surveypool surveypool, Survey survey, ModelMap modelMap) {

		String svyno = "";
		svyno = request.getParameter("svyno");

		String testcode = svyno.split("_")[0];
		String subidx = svyno.split("_")[1];

		modelMap.addAttribute("testcode", testcode);
		modelMap.addAttribute("subidx", subidx);

		List<UsercodeVO> code2List = usercodeSvc.selRadarCode();
		modelMap.addAttribute("code2List", code2List);

		return "surveypool/detail2";
	}

	@RequestMapping(value = "/surveypoolDelete", method = RequestMethod.POST)
	public String surveypoolDelete(HttpServletRequest request) {
		String sn = request.getParameter("sn");

		surveypoolSvc.deleteByPrimaryKey(Integer.parseInt(sn));

		return "redirect:surveypoolList";
	}
}
