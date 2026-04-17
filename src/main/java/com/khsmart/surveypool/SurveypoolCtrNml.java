package com.khsmart.surveypool;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.khsmart.kr.Member1Svc;

import edumgt.common.util.SearchVO;

@Controller
public class SurveypoolCtrNml {

	@Autowired
	private SurveypoolSvcNml surveypoolSvc;
	@Autowired
	private Member1Svc member1Svc;

	/* 시험 목록 - 응시자 포함 */
	@RequestMapping(value = "/selectVwResponse")
	public String selectVwResponse(HttpServletRequest request, SearchVO searchVO, HttpSession session,
			surveypoolExampleNml example, ModelMap modelMap) {

		example.pageCalculate(surveypoolSvc.countVwResponse(example));
		List<?> splist = surveypoolSvc.selectVwResponse(example);
		modelMap.addAttribute("splist", splist);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("survey2/responseList");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "survey2/responseList";

		} else {

			return "common/Permi";
		}

	}

	/* 각 응시자 별 시험 결과 */
	@RequestMapping(value = "/selectVwResponseOne")
	public String selectVwResponseOne(HttpServletRequest request, surveypoolExampleNml example, ModelMap modelMap) {

		String testcode = "0";
		testcode = request.getParameter("testcode");

		String idx = "0";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");
		}

		String uuid = "0";
		if (request.getParameter("uuid") != null) {
			uuid = request.getParameter("uuid");
		}

		String testicon = "";
		if (request.getParameter("testicon") != null) {
			testicon = request.getParameter("testicon");
		}

		example.setTestcode(testcode);
		example.setIdx(idx);

		List<?> hhlist = surveypoolSvc.selectVwResHumanList(example);
		modelMap.addAttribute("hhlist", hhlist);

		surveypoolnml splist = new surveypoolnml();

		if (!uuid.equals("0")) {
			example.setId(uuid.split("-")[0]);
			example.setMemid(uuid.split("-")[0]);

			splist = surveypoolSvc.selectVwResponseOne(example);
			splist.setMemid(uuid.split("-")[0]);
			splist.setTesticon(testicon);

			surveypoolnml dt1 = new surveypoolnml();
			dt1 = surveypoolSvc.selTData1(splist);

			surveypoolnml dt2 = new surveypoolnml();
			dt2 = surveypoolSvc.selTData2(splist);

			splist.setRanking(dt1.getRanking());
			splist.setMxpoint(dt2.getMxpoint());
			splist.setAvpoint(dt2.getAvpoint());
			splist.setTcnt(dt2.getTcnt());

			List<?> radarList;
			if (testicon.equals("DBT")) {
				radarList = surveypoolSvc.selRadarKh(example);
			} else {
				radarList = surveypoolSvc.selRadarone(example);
			}
			modelMap.addAttribute("radarList", radarList);

			modelMap.addAttribute("splist", splist);

		}

		modelMap.addAttribute("testcode", testcode);

		String originalInput = uuid;
		Base64 base64 = new Base64();
		String encodedString = new String(base64.encode(originalInput.getBytes()));

		modelMap.addAttribute("uuid", encodedString);

		modelMap.addAttribute("idx", idx);
		modelMap.addAttribute("testicon", testicon);

		return "survey2/ressvyList";
	}

	/* 각 응시자 별 시험 결과 */
	@RequestMapping(value = "/selExamRsltUser")
	public String selExamRsltUser(HttpServletRequest request, surveypoolExampleNml example, ModelMap modelMap) {

		String testcode = "0";
		testcode = request.getParameter("testcode");

		String memid = "";
		memid = request.getParameter("memid");

		String testicon = "DBT";

		example.setTestcode(testcode);
		example.setMemid(memid);

		surveypoolnml splist = new surveypoolnml();

		splist = surveypoolSvc.selectVwResponseOne(example);
		splist.setMemid(memid);
		splist.setTesticon("DBT");

		surveypoolnml dt1 = new surveypoolnml();
		dt1 = surveypoolSvc.selTData1(splist);

		surveypoolnml dt2 = new surveypoolnml();
		dt2 = surveypoolSvc.selTData2(splist);

		splist.setRanking(dt1.getRanking());
		splist.setMxpoint(dt2.getMxpoint());
		splist.setAvpoint(dt2.getAvpoint());
		splist.setTcnt(dt2.getTcnt());

		List<?> radarList;
		if (testicon.equals("DBT")) {
			radarList = surveypoolSvc.selRadarKh(example);
		} else {
			radarList = surveypoolSvc.selRadarone(example);
		}
		modelMap.addAttribute("radarList", radarList);

		modelMap.addAttribute("splist", splist);

		modelMap.addAttribute("testcode", testcode);

		modelMap.addAttribute("testicon", testicon);
		
		
		
		List<?> hhlist;
		hhlist = surveypoolSvc.selUserExamAnsDetail(example);
		modelMap.addAttribute("hhlist", hhlist);
		
		

		return "survey2/resexamuser";
	}

	/* 각 응시자 별 시험 결과 별도 URL */
	@RequestMapping(value = "/qr")
	public String selectVwResponseOneKhOnline(HttpServletRequest request, surveypoolExampleNml example,
			ModelMap modelMap) {

		String testcode = "0";
		testcode = request.getParameter("t");

		String idx = "0";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");
		}

		String uuid = "0";
		if (request.getParameter("u") != null) {
			uuid = request.getParameter("u");
		}

		String decodedString = new String(Base64.decodeBase64(uuid.getBytes()));
		uuid = decodedString;

		String testicon = "";
		if (request.getParameter("c") != null) {
			testicon = request.getParameter("c");
		}
		testicon = "D";

		example.setTestcode(testcode);
		example.setIdx(idx);

		List<?> hhlist = surveypoolSvc.selectVwResHumanList(example);
		modelMap.addAttribute("hhlist", hhlist);

		surveypoolnml splist = new surveypoolnml();

		if (!uuid.equals("0")) {
			example.setId(uuid.split("-")[0]);
			example.setMemid(uuid.split("-")[0]);

			example.setTestcode(uuid.split("-")[1]);

			splist = surveypoolSvc.selectVwResponseOne(example);
			splist.setMemid(uuid.split("-")[0]);
			splist.setTesticon(testicon);

			surveypoolnml dt1 = new surveypoolnml();
			dt1 = surveypoolSvc.selTData1(splist);

			surveypoolnml dt2 = new surveypoolnml();
			dt2 = surveypoolSvc.selTData2(splist);

			splist.setRanking(dt1.getRanking());
			splist.setMxpoint(dt2.getMxpoint());
			splist.setAvpoint(dt2.getAvpoint());
			splist.setTcnt(dt2.getTcnt());

			List<?> radarList;
			if (testicon.equals("D")) {
				radarList = surveypoolSvc.selRadarKh(example);
			} else {
				radarList = surveypoolSvc.selRadarone(example);
			}
			modelMap.addAttribute("radarList", radarList);

			modelMap.addAttribute("splist", splist);

		}

		modelMap.addAttribute("testcode", testcode);

		return "survey2/ressvyListUrlAccess";
	}

	@RequestMapping(value = "/SchoolTrip")
	public String SchoolTrip(HttpServletRequest request, surveypoolExampleNml example, ModelMap modelMap) {

		return "survey2/ressvyList2";
	}

	@RequestMapping(value = "/surveyNMLListEDM")
	public String surveyListEDM(HttpServletRequest request, surveypoolExampleNml example, ModelMap modelMap) {

		List<?> listrel3 = surveypoolSvc.selectListSvType();
		modelMap.addAttribute("listrel3", listrel3);

		String svtype = "";
		if (request.getParameter("svtype") != null) {
			svtype = request.getParameter("svtype");
			example.setSvtype(svtype);

		}

		example.pageCalculate(surveypoolSvc.countByExample2(example));

		List<?> listview = surveypoolSvc.selectByExample2(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "survey2/list";
	}

	@RequestMapping(value = "/surveyNMLFormEDM")
	public String surveyFormEDM(HttpServletRequest request, surveypoolnml surveypool, ModelMap modelMap) {

		return "survey2/detail";
	}

	@RequestMapping(value = "/surveyNMLReadEDM")
	public String surveyReadEDM(HttpServletRequest request, surveypoolnml surveypool, ModelMap modelMap) {

		String sn = request.getParameter("sn");
		surveypool = surveypoolSvc.selectByPrimaryKey2(Integer.parseInt(sn));

		String ctudsn = "";
		ctudsn = surveypoolSvc.selectOneCtSn(Integer.parseInt(sn));

		List<?> cdctlist = surveypoolSvc.selectCdCtusfk();
		modelMap.addAttribute("cdctlist", cdctlist);

		modelMap.addAttribute("surveypool", surveypool);

		modelMap.addAttribute("ctudsn", ctudsn);

		return "survey2/detail";
	}

	@RequestMapping(value = "/surveyNMLDeleteEDM", method = { RequestMethod.GET, RequestMethod.POST })
	public String surveyDeleteEDM(HttpServletRequest request, surveypoolnml surveypool, ModelMap modelMap) {

		String sn = request.getParameter("sn");
		surveypoolSvc.deleteSvy(Integer.parseInt(sn));

		return "redirect:surveyListEDM";
	}

	@RequestMapping(value = "/surveyNMLSaveEDM", method = { RequestMethod.GET, RequestMethod.POST })
	public String surveySaveEDM(surveypoolExampleNml example, HttpServletRequest request, surveypoolnml surveypool,
			ModelMap modelMap, RedirectAttributes redirectAttributes) {

		String ctudsn = "";
		ctudsn = request.getParameter("ctudsn");

		String svyMaxSn = "";

		if (surveypool.getSn() == null) {

			surveypoolSvc.insert(surveypool);

			svyMaxSn = surveypoolSvc.selMaxSn();

			surveypoolnml svy2 = new surveypoolnml();

			svy2.setSvyno(svyMaxSn);

			svy2.setCtudsn(ctudsn);

			surveypoolSvc.insertCtCdSN(svy2);

		} else {
			surveypoolSvc.updateByPrimaryKey2(surveypool);

			surveypoolnml svy2 = new surveypoolnml();

			svy2.setSvyno(String.valueOf(surveypool.getSn()));
			svy2.setCtudsn(ctudsn);

			surveypoolSvc.updateCtCdSN(svy2);

		}

		redirectAttributes.addAttribute("svtype", surveypool.getSvtype());
		return "redirect:surveyListEDM";

	}

	@RequestMapping(value = "/dynamicSvyRes", method = { RequestMethod.GET, RequestMethod.POST })
	public String dynamicSvyRes(HttpServletRequest request) {

		surveypoolnml sp = new surveypoolnml();

		String hidodr = "";
		String hidsvyno = "";
		String hiduuid = "";

		String hiduserans = "";
		String hidemail = "";
		String hidusername = "";

		String hiddatepick = "";

		if (request.getParameter("hiddatepick") != null) {
			hiddatepick = request.getParameter("hiddatepick");
		}

		if (request.getParameter("hiduserans") != null) {
			hiduserans = request.getParameter("hiduserans");
		}

		if (request.getParameter("hidemail") != null) {
			hidemail = request.getParameter("hidemail");
		}
		if (request.getParameter("hidusername") != null) {
			hidusername = request.getParameter("hidusername");
		}

		hidsvyno = request.getParameter("hidsvyno");
		hiduuid = request.getParameter("hiduuid");

		sp.setHidsvyno(hidsvyno);
		sp.setHiduuid(hiduuid);
		sp.setHiduserans(hiduserans);

		sp.setHidusername(hidusername);
		sp.setHidemail(hidemail);
		sp.setHiddatepick(hiddatepick);

		if (!hidemail.equals("") && !hidusername.equals("") && "".equals(hiduserans)) {

			surveypoolSvc.dynamicSvyResUp(sp);

		} else {

			if (Integer.parseInt(hiduserans.substring(1, 3).replace(":", "")) > 9) {

				hidodr = hiduserans.substring(1, 3); // 10 번 이상
			} else {
				hidodr = hiduserans.substring(1, 2); // 10번 미만
			}

			sp.setHidodr(hidodr);

			surveypoolSvc.dynamicSvyRes(sp);
		}

		return "common/dummy3";

	}

	@RequestMapping(value = "/surveypoolNMLFormEDM", method = { RequestMethod.GET, RequestMethod.POST })
	public String surveypoolFormEDM(HttpServletRequest request, surveypoolnml surveypool, surveypoolnml survey,
			ModelMap modelMap) {

		survey = surveypoolSvc.selectByPrimaryKey2(Integer.parseInt(surveypool.getSvyno()));
		modelMap.addAttribute("survey", survey);
		return "surveypool2/detail";
	}

	@RequestMapping(value = "/surveypoolNMLListEDM")
	public String survey0poolList0EDM(HttpServletRequest request, surveypoolExampleNml example, ModelMap modelMap) {

		List<?> listrel3 = surveypoolSvc.selectListSvy();
		modelMap.addAttribute("listrel3", listrel3);

		@SuppressWarnings("unused")
		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno");

		}

		example.pageCalculate(surveypoolSvc.countByExample(example));

		List<?> listview = surveypoolSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "surveypool2/list";
	}

	@RequestMapping(value = "/surveypoolNMLSaveEDM", method = { RequestMethod.GET, RequestMethod.POST })
	public String surveypoolSaveEDM(surveypoolExampleNml example, HttpServletRequest request, surveypoolnml surveypool,
			ModelMap modelMap, RedirectAttributes redirectAttributes) {

		if (surveypool.getSn() == null) {
			surveypoolSvc.insertSvypool(surveypool);

		} else {
			surveypoolSvc.updateByPrimaryKey(surveypool);

		}

		redirectAttributes.addAttribute("svyno", surveypool.getSvyno());
		return "redirect:survey0poolList0EDM";

	}

	@RequestMapping(value = "/surveypoolNMLReadEDM", method = { RequestMethod.GET, RequestMethod.POST })
	public String survey0poolRead0EDM(HttpServletRequest request, surveypoolnml surveypool, surveypoolnml survey,
			ModelMap modelMap) {

		String sn = request.getParameter("sn");
		surveypool = surveypoolSvc.selectByPrimaryKey(Integer.parseInt(sn));

		survey = surveypoolSvc.selectByPrimaryKey2(Integer.parseInt(surveypool.getSvyno()));
		modelMap.addAttribute("survey", survey);

		modelMap.addAttribute("surveypool", surveypool);

		return "surveypool2/detail";
	}

}
