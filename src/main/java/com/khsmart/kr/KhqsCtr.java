package com.khsmart.kr;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import com.ultarischool.surveypool.SurveypoolSvc;
import com.ultarischool.surveypool.surveypool;
import com.ultarischool.usercode.UsercodeSvc;
import com.ultarischool.usercode.UsercodeVO;

import edumgt.common.util.SearchVO;

@Controller
public class KhqsCtr {

	@Autowired
	private KhqsSvc khqsSvc;

	@Autowired
	private UsercodeSvc usercodeSvc;

	@Autowired
	private SurveypoolSvc surveypoolSvc;

	@Autowired
	private StorageServcie fservcie;

	@Autowired
	private Member1Svc member1Svc;

	/* 서술형 문항 목록 */
	@RequestMapping(value = "/khqslist")
	public String khqslist(HttpServletRequest request, SearchVO searchVO, HttpSession session, ModelMap modelMap) {

		// Q1 문항 처리
		khqsSvc.insertkhqstnjungdap();

		searchVO.pageCalculate(khqsSvc.selectCount(searchVO));
		List<?> listview = khqsSvc.selectList(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		khqsSvc.insertkhqstnans1();
		khqsSvc.insertkhqstnans2();
		khqsSvc.insertkhqstnans3();
		khqsSvc.insertkhqstnans4();
		khqsSvc.insertkhqstnans5();

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("khqs/khqslist");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "khqs/khqslist";

		} else {

			return "common/Permi";
		}

	}

	/* web editor image upload */
	@RequestMapping(value = "/image3", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody String imageUpload3(HttpServletRequest request, @RequestPart MultipartFile file) {

		String domain = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
		String finalImgUrl = "";
		try {
			KhqsVo result = fservcie.upload(file);

			finalImgUrl = domain + "/admin/" + result.getFname();

		} catch (Exception ex) {
			ex.printStackTrace();

		}

		String rtns = "{\"errno\": 0, " + "\"data\": {" + "\"url\": \"" + finalImgUrl + "\"," + "\"alt\": \"Image\","
				+ "\"href\": \"Image\"" + "} } ";

		return rtns;

	}

	/* 시험 시작 */
	@RequestMapping(value = "/teststart")
	public String teststart(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String testcode = "";
		if (request.getParameter("testcode") != null) {
			testcode = request.getParameter("testcode").split("_")[0];
		}

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");
		}

		KhqsVo kvo = new KhqsVo();
		kvo.setTestcode(testcode);
		kvo.setUsersessionid(userid);

		String yn = "0";
		if (khqsSvc.selKhTestUserCnt(kvo) != null) {
			yn = khqsSvc.selKhTestUserCnt(kvo);
		}
		modelMap.addAttribute("yn", yn);

		session.setAttribute("EXAMUSERID", userid);
		modelMap.addAttribute("userid", userid);

		String dir = "";
		if (request.getParameter("dir") != null) {
			dir = request.getParameter("dir").split("_")[0];
		}

		@SuppressWarnings("unused")
		String qsn = "";
		String tord = "";
		@SuppressWarnings("unused")
		String qstype = "";

		if (request.getParameter("qsn") != null) {
			qsn = request.getParameter("qsn");
		}
		if (request.getParameter("tord") != null) {
			tord = request.getParameter("tord");
		}
		if (request.getParameter("qstype") != null) {
			qstype = request.getParameter("qstype");
		}

		KhqsVo khtestvo = new KhqsVo();
		khtestvo = khqsSvc.selKhTest(testcode);
		modelMap.addAttribute("khtestvo", khtestvo);

		searchVO.pageCalculate(khqsSvc.selectCount2(searchVO));
		List<?> listview = khqsSvc.selectList3(testcode);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		String maxtord = "";
		maxtord = khtestvo.getMaxtord();
		modelMap.addAttribute("maxtord", maxtord);

		modelMap.addAttribute("tsn", khtestvo.getSn());
		modelMap.addAttribute("testcode", testcode);

		KhqsVo khqsvo = new KhqsVo();

		int TargetQsn = 0;

		surveypool svp = new surveypool();
		svp.setUsersessionid(userid);
		svp.setExamno(testcode);

		KhqsVo stepvo = new KhqsVo();

		if (tord.equals("") && dir.equals("right")) {

			khqsvo = khqsSvc.selectMinKhqs(Integer.parseInt(khtestvo.getSn()));
			modelMap.addAttribute("khqsvo", khqsvo);

			if ( !khqsvo.getQstype().equals("Q1") ) {
				List<?> listAns = khqsSvc.selQansList(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			} else {
				List<?> listAns = khqsSvc.selQansQ1List(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			}
			
			
			
			
			TargetQsn = Integer.parseInt(khqsvo.getQsn());
			

			modelMap.addAttribute("qsn", khqsvo.getQsn());
			modelMap.addAttribute("tord", khqsvo.getTord());
			modelMap.addAttribute("qstype", khqsvo.getQstype());

			svp.setQsn(khqsvo.getQsn());

			qsn = khqsvo.getQsn();

			stepvo.setQsn(svp.getQsn());
			stepvo.setTsn(khtestvo.getSn());

			stepvo = khqsSvc.selStepByStep(stepvo);
			modelMap.addAttribute("step", stepvo.getStep());
			modelMap.addAttribute("mx", stepvo.getMx());

		}

		if (!tord.equals("") && dir.equals("right")) {

			KhqsVo dummy = new KhqsVo();
			dummy.setTord(tord);
			dummy.setTsn(khtestvo.getSn());

			khqsvo = khqsSvc.selectNextKhqs(dummy);
			modelMap.addAttribute("khqsvo", khqsvo);

			
			if ( !khqsvo.getQstype().equals("Q1") ) {
				List<?> listAns = khqsSvc.selQansList(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			} else {
				List<?> listAns = khqsSvc.selQansQ1List(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			}
			
			TargetQsn = Integer.parseInt(khqsvo.getQsn());
			

			modelMap.addAttribute("qsn", khqsvo.getQsn());
			modelMap.addAttribute("tord", khqsvo.getTord());
			modelMap.addAttribute("qstype", khqsvo.getQstype());

			svp.setQsn(khqsvo.getQsn());

			stepvo.setQsn(svp.getQsn());
			stepvo.setTsn(khtestvo.getSn());

			stepvo = khqsSvc.selStepByStep(stepvo);
			modelMap.addAttribute("step", stepvo.getStep());
			modelMap.addAttribute("mx", stepvo.getMx());

		}

		if (!tord.equals("1") && dir.equals("left")) {

			KhqsVo dummy = new KhqsVo();
			dummy.setTord(tord);
			dummy.setTsn(khtestvo.getSn());

			khqsvo = khqsSvc.selectPrevKhqs(dummy);
			modelMap.addAttribute("khqsvo", khqsvo);

			if ( !khqsvo.getQstype().equals("Q1") ) {
				List<?> listAns = khqsSvc.selQansList(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			} else {
				List<?> listAns = khqsSvc.selQansQ1List(Integer.parseInt(khqsvo.getQsn()));
				modelMap.addAttribute("listAns", listAns);
			}
			TargetQsn = Integer.parseInt(khqsvo.getQsn());
			
			modelMap.addAttribute("qsn", khqsvo.getQsn());
			modelMap.addAttribute("tord", khqsvo.getTord());
			modelMap.addAttribute("qstype", khqsvo.getQstype());

			svp.setQsn(khqsvo.getQsn());

			stepvo.setQsn(svp.getQsn());
			stepvo.setTsn(khtestvo.getSn());

			stepvo = khqsSvc.selStepByStep(stepvo);
			modelMap.addAttribute("step", stepvo.getStep());
			modelMap.addAttribute("mx", stepvo.getMx());

		}

		KhqsVo Q1RAns = new KhqsVo();
		Q1RAns = khqsSvc.selQ1RightAns(TargetQsn);
		modelMap.addAttribute("Q1RAns", Q1RAns);

		String tmp = "";
		if (surveypoolSvc.getEdmExamKh2(svp) != null) {
			svp = surveypoolSvc.getEdmExamKh2(svp);

			tmp = svp.getEdumgtsolutionanshidden().replace("||", "");
			tmp = tmp.replace(svp.getQsn(), "");

			svp.setEdumgtsolutionanshidden("제출답안: " + tmp);
		}
		modelMap.addAttribute("svp", svp);

		String settime = "";
		svp.setTestcode(testcode);
		settime = surveypoolSvc.getTimeTestMn(svp);
		modelMap.addAttribute("settime", settime);

		String sessiontime = "";
		if (request.getParameter("sessiontime") != null) {
			sessiontime = request.getParameter("sessiontime");
		}
	

		if (dir.equals("")) {
			modelMap.addAttribute("start", "start1");
			session.setAttribute("sessiontime", "");
			return "khqs/teststart";
		} else if (!dir.equals("") && !khqsvo.getQstype().equals("")) {
			modelMap.addAttribute("start", "no");
			session.setAttribute("sessiontime", sessiontime);
			return "khqs/test" + khqsvo.getQstype();
		} else {
			modelMap.addAttribute("start", "start2");
			session.setAttribute("sessiontime", "");
			return "khqs/teststart";

		}

	}

	/* 시험지별 문항 목록 */
	@RequestMapping(value = "/khqslist2")
	public String khqslist2(HttpServletRequest request, 
			SearchVO searchVO, ModelMap modelMap) {

		String svyno = "";
		if (request.getParameter("svyno") != null) {
			svyno = request.getParameter("svyno").split("_")[0];
		}
		
		String qname = "";
		if (request.getParameter("qname") != null) {
			qname = request.getParameter("qname");
		}

		KhqsVo khtestvo = new KhqsVo();
		khtestvo = khqsSvc.selKhTest(svyno);
		searchVO.setTestcode(khtestvo.getTestcode());
		searchVO.setSearchkey(khtestvo.getSearchkey());
		
		searchVO.setQname(qname);

		searchVO.pageCalculate(khqsSvc.selectCount2(searchVO));
		List<?> listview = khqsSvc.selectList2(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		modelMap.addAttribute("khtestvo", khtestvo);
		
		modelMap.addAttribute("qname", qname);
		modelMap.addAttribute("svyno", svyno);

		return "khqs/khqslist2";
	}

	/* 문항 상세 */
	@RequestMapping(value = "/khqsread")
	public String khqsread(KhqsVo khqsvo, SearchVO searchVO, HttpServletRequest request, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		khqsvo = khqsSvc.selectKhqs(Integer.parseInt(sn));
		modelMap.addAttribute("khqsvo", khqsvo);

		List<UsercodeVO> leccodeList = usercodeSvc.selLecCdList2();
		modelMap.addAttribute("leccodeList", leccodeList);
		modelMap.addAttribute("searchVO", searchVO);

		if ( !khqsvo.getQstype().equals("Q1") ) {
			List<?> listAns = khqsSvc.selQansList(Integer.parseInt(sn));
			modelMap.addAttribute("listAns", listAns);
		} else {
			List<?> listAns = khqsSvc.selQansQ1List(Integer.parseInt(sn));
			modelMap.addAttribute("listAns", listAns);
		}
		

		return "khqs/khqsread";
	}

	@RequestMapping(value = "/dbttimer")
	public String dbttimer(HttpServletRequest request, HttpSession session, ModelMap modelMap) {

		return "common/dummy6";

	}

	@RequestMapping(value = "/khqsform")
	public String khqsform(HttpServletRequest request, ModelMap modelMap) {

		List<UsercodeVO> leccodeList = usercodeSvc.selLecCdList2();
		modelMap.addAttribute("leccodeList", leccodeList);

		String quuid = "";
		quuid = UUID.randomUUID().toString().replace("-", "");
		modelMap.addAttribute("quuid", quuid);

		return "khqs/khqsform";

	}

	@RequestMapping(value = "/khqssave")
	public String khqssave(HttpServletRequest request, KhqsVo khqsvo, ModelMap modelMap) {
		String[] answord = new String[] { "", "", "", "", "", "" };

		String qstsubject_h = "";
		if (request.getParameter("qstsubject_h") != null) {
			qstsubject_h = request.getParameter("qstsubject_h");
		}

		khqsvo.setQstsubject(qstsubject_h);
		khqsSvc.insertKhqs(khqsvo);

		int maxsn = 0;
		maxsn = khqsSvc.selectKhqsMaxSn();

		if (request.getParameterValues("answord") != null) {
			answord = request.getParameterValues("answord");
		}

		KhqsVo khqsvo2 = new KhqsVo();
		khqsvo2.setFkuuid(khqsvo.getQuuid());
		khqsvo2.setQstsn(String.valueOf(maxsn));

		for (int i = 0; i < answord.length; i++) {

			if (!answord[i].equals("")) {
				khqsvo2.setAnsword(answord[i]);
				khqsSvc.insertkhqstnans(khqsvo2);
			}
		}

		return "redirect:/khqslist";
	}

	@RequestMapping(value = "/khqsupdate")
	public String khqsupdate(HttpServletRequest request, KhqsVo khqsvo, ModelMap modelMap) {

		String[] answord = new String[] { "", "", "", "", "", "" };

		String qstsubject_h = "";
		if (request.getParameter("qstsubject_h") != null) {
			qstsubject_h = request.getParameter("qstsubject_h");
		}

		String qstsubject2 = "";
		if (request.getParameter("qstsubject2") != null) {
			qstsubject2 = request.getParameter("qstsubject2");
		}

		String qstword = "";
		if (request.getParameter("qstword") != null) {
			qstword = request.getParameter("qstword");
		}

		String qstword2 = "";
		if (request.getParameter("qstword2") != null) {
			qstword2 = request.getParameter("qstword2");
		}
		
		String qstype = "";
		if (request.getParameter("qstype") != null) {
			qstype = request.getParameter("qstype");
		}

		khqsvo.setQstsubject(qstsubject_h);
		khqsvo.setQstsubject2(qstsubject2);

		khqsvo.setQstword(qstword);
		khqsvo.setQstword2(qstword2);

		khqsSvc.updateKhqs(khqsvo);

		khqsSvc.delkhqstnAnsByQst(Integer.parseInt(khqsvo.getSn()));

		if (request.getParameterValues("answord") != null) {
			answord = request.getParameterValues("answord");
		}

		KhqsVo khqsvo2 = new KhqsVo();
		khqsvo2.setFkuuid(khqsvo.getQuuid());
		khqsvo2.setQstsn(khqsvo.getSn());

		for (int i = 0; i < answord.length; i++) {
			
			
			
			if (!qstype.equals("Q1")) {
				if (!answord[i].equals("")) {
					khqsvo2.setAnsword(answord[i]);
					khqsSvc.insertkhqstnans(khqsvo2);
				}
			} else {
				if (!answord[i].equals("")) {
					if (i == 0 ) {khqsvo2.setJungdap("check");}
					if (i != 0 ) {khqsvo2.setJungdap(Integer.toString(i));}
					khqsvo2.setAnsword(answord[i]);
					khqsSvc.insUpkhqstnansQ1(khqsvo2);
				}
			}
		}

		return "redirect:/khqslist";
	}

	@RequestMapping(value = "/khqsdelete")
	public String khqsdelete(HttpServletRequest request) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		khqsSvc.deleteedmsaveexam1(Integer.parseInt(sn));
		khqsSvc.deletekhtestqstn1(Integer.parseInt(sn));
		khqsSvc.deletekhqstnans1(Integer.parseInt(sn));
		khqsSvc.deleteKhqs(Integer.parseInt(sn));

		return "redirect:/khqslist";
	}

	/* 시험 데이타 삭제 초기화 */
	@RequestMapping(value = "/deledmsaveexamuser")
	public String deledmsaveexamuser(HttpServletRequest request, ModelMap modelMap) {

		String examno = "";
		if (request.getParameter("examno") != null) {
			examno = request.getParameter("examno");
		}
		String usersessionid = "";
		if (request.getParameter("usersessionid") != null) {
			usersessionid = request.getParameter("usersessionid");
		}
		KhqsVo khqsvo2 = new KhqsVo();
		khqsvo2.setExamno(examno);
		khqsvo2.setUsersessionid(usersessionid);

		khqsSvc.bkpedmsaveexamuserhis(khqsvo2);

		khqsSvc.deledmsaveexamuser(khqsvo2);

		modelMap.addAttribute("val", "기존 시험 결과 백업 후 초기화 하였습니다.");

		return "common/dummy2";
	}

	/* 문항 순서 변경 */
	@RequestMapping(value = "/khtestqstnorder")
	public String khtestqstnorder(HttpServletRequest request, KhqsVo khqsvo, ModelMap modelMap) {
		if (!khqsvo.getTord().equals("0")) {
			khqsSvc.delkhtestqstn(khqsvo);
			khqsSvc.inskhtestqstn(khqsvo);
			modelMap.addAttribute("val", "추가 하였습니다.");
			return "common/dummy2";
		} else if (khqsvo.getTord().equals("0")) {
			khqsSvc.delkhtestqstn(khqsvo);
			modelMap.addAttribute("val", "제외 하였습니다.");
			return "common/dummy2";
		} else {
			return "common/dummy4";

		}

	}

}
