package com.ultarischool.usert;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
//import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.khsmart.kr.Member1Svc;
import com.khsmart.kr.StatSvc;
import com.ultarischool.course.CourseSvc;
import com.ultarischool.course.CourseVO;
import com.ultarischool.etcgo.EtcgoSvc;
import com.ultarischool.etcgo.etcgo;

import com.ultarischool.usercode.Separation;
import com.ultarischool.usercode.UsercodeExample;
import com.ultarischool.usercode.UsercodeSvc;
import com.ultarischool.usercode.UsercodeVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.LeftMenuUtil;
import edumgt.common.util.SearchVO;

import com.ultarischool.sms.SmsSvc;
import com.kh.lms.student.LmsStudentActivityService;
import com.kh.lms.student.LmsStudentMypageService;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

@SuppressWarnings("unused")
@Controller
public class UsertCtr {

	@Autowired
	private StatSvc statSvc;

	@Autowired
	private SmsSvc smsSvc;

	@Autowired
	private UsertSvc usertSvc;

	@Autowired
	private CourseSvc courseSvc;

	@Autowired
	private UsercodeSvc usercodeSvc;

	@Autowired
	private Member1Svc member1Svc;

	@Autowired
	private EtcgoSvc etcgoSvc;

	@Autowired
	private LmsStudentActivityService lmsStudentActivityService;

	@Autowired
	private LmsStudentMypageService lmsStudentMypageService;

	@RequestMapping(value = "/mmtest")
	public String mmtest(usertExample userExample, ModelMap modelMap, UsercodeExample codeExample) {

		return "common/dummy5";
	}

	@RequestMapping(value = "/kkotest")
	public String kkotest(usertExample userExample, ModelMap modelMap, UsercodeExample codeExample) {

		return "common/dummy3";
	}

	@RequestMapping(value = "/kkotest2")
	public String kkotest2(HttpServletRequest request, usertExample userExample, ModelMap modelMap,
			UsercodeExample codeExample) {

		String suburl = "https://biz.moashot.com/ext/api/sendTalk.asp";
		String fromNumber = "07076883655";

		String toNumber = request.getParameter("toNumber");
		String template_code = request.getParameter("template_code");

		String username = request.getParameter("username");
		String prdname = request.getParameter("prdname");

		String delcom = request.getParameter("delcom");
		String delno = request.getParameter("delno");

		String testmsg = "{\"uid\": \"hongjimun\",\"pwd\": \"info123!@#\",\"fromNumber\": \""

				+ fromNumber + "\",\"senderKey\": \"35906cf4342a7f7f33f0a80ba57b2c600962bef5\", \r\n "
				+ "\"template_code\": \""

				+ template_code + "\",\"title\": \"테스트\",\"messages\": \r\n "
				+ "[{\"indexCode\": \"001\",	\"toNumber\": \"" + toNumber + "\", \r\n "
				+ "\"text\": \"안녕하세요 널스에듀입니다.\\r\\n#" + username + "#님의 상품 발송 안내드립니다.\\r\\n▶ 상품명 : #" + prdname
				+ "#\\r\\n▶ 택배사 :#" + delcom + "#\\r\\n▶ 운송장번호 : #" + delno
				+ "# 택배사의 배송이 시작되면 배송진행 상태 확인이 가능합니다.감사합니다.\", \r\n" + "\"buttons\": [ \r\n"
				+ "{\"button_type\": \"DS\",\"button_name\": \"배송 조회하기\"} \r\n" + "] } ] } \r\n" + "";

		HttpURLConnection conn;
		String result = "";
		String error = "";

		URL url;
		try {
			url = new URL(suburl);

			try {
				conn = (HttpURLConnection) url.openConnection();
				conn.setConnectTimeout(5000);

				conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

				conn.setDoOutput(true);
				conn.setDoInput(true);
				conn.setRequestMethod("POST");
				OutputStream os = conn.getOutputStream();

				os.write(testmsg.getBytes("UTF-8"));

				os.close();

				InputStream in = new BufferedInputStream(conn.getInputStream());
				result = org.apache.commons.io.IOUtils.toString(in, "UTF-8");
				in.close();
				conn.disconnect();

			} catch (IOException e) {
				error += e.getMessage();
				e.printStackTrace();
			}

		} catch (MalformedURLException e) {
			error += e.getMessage();
			e.printStackTrace();
		}

		modelMap.addAttribute("result", result + "<br>-------<br>" + error);
		return "common/dummy4";
	}

	@RequestMapping(value = "/kkotest211")
	public String kkotest211(HttpServletRequest request, usertExample userExample, ModelMap modelMap,
			UsercodeExample codeExample) {

		String suburl = "https://biz.moashot.com/ext/api/sendTalk.asp";
		String fromNumber = "07076883655";

		String toNumber = request.getParameter("toNumber");
		String template_code = request.getParameter("template_code");

		String username = request.getParameter("username");

		// String prdname = request.getParameter("prdname");
		String prdname = "김현수의 병원 자기소개서 기본 첨삭 48시간 이내 완성!";

		// String wdate = request.getParameter("wdate");
		String wdate = "2022-08-01";

		// String price = request.getParameter("price");
		String price = "250,000원";

		String delcom = request.getParameter("delcom");
		String delno = request.getParameter("delno");

		String testmsg = "{\"uid\": \"hongjimun\",\"pwd\": \"info123!@#\",\"fromNumber\": \""

				+ fromNumber + "\",\"senderKey\": \"35906cf4342a7f7f33f0a80ba57b2c600962bef5\", \r\n "
				+ "\"template_code\": \""

				+ template_code + "\",\"title\": \"테스트\",\"messages\": \r\n "
				+ "[{\"indexCode\": \"999\",	\"toNumber\": \"" + toNumber + "\", \r\n "
				+ "\"text\": \"안녕하세요 널스에듀입니다.\\r\\n#{" + username + "}님의 상품 구매가 완료되었습니다.\\r\\n▶ 주문일 : #{" + wdate
				+ "}\\r\\n▶ 상품명 :#{" + prdname + "}\\r\\n▶ 결제금액 : #{" + price
				+ "} 구매 내역은 마이페이지의 \"상품구매 내역\"에서 확인하실 수 있습니다.\\r\\n" +

				"기타 문의사항이 있으시면, 홈페이지 1:1문의하기를 이용해주시기 바랍니다.\\r\\n"

				+ "감사합니다.\", \\r\\n" + " " +

				"} ] } \r\n";

		HttpURLConnection conn;
		String result = "";
		String error = "";

		URL url;
		try {
			url = new URL(suburl);

			try {
				conn = (HttpURLConnection) url.openConnection();
				conn.setConnectTimeout(5000);

				conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

				conn.setDoOutput(true);
				conn.setDoInput(true);
				conn.setRequestMethod("POST");
				OutputStream os = conn.getOutputStream();

				os.write(testmsg.getBytes("UTF-8"));

				os.close();

				InputStream in = new BufferedInputStream(conn.getInputStream());
				result = org.apache.commons.io.IOUtils.toString(in, "UTF-8");
				in.close();
				conn.disconnect();

			} catch (IOException e) {
				error += e.getMessage();
				e.printStackTrace();
			}

		} catch (MalformedURLException e) {
			error += e.getMessage();
			e.printStackTrace();
		}

		modelMap.addAttribute("result", testmsg + "<br>-------<br>" + error);
		return "common/dummy4";
	}

	@RequestMapping(value = "/tutorList")
	public String tutorList(usertExample userExample, ModelMap modelMap, UsercodeExample codeExample) {

		userExample.pageCalculate(usertSvc.selectCountHtt(userExample));

		List<UsertVO> tutorList = usertSvc.selectHtt(userExample);

		modelMap.addAttribute("tutorList", tutorList);

		modelMap.addAttribute("searchVO", userExample);

		return "usert/tutorList";
	}

	/* 수강생 정보 수정 */
	@RequestMapping(value = "/studentSave")
	public String studentSave(usertExample example, HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		if (!"".equals(sn)) {
			usertSvc.updateByPrimaryKey(usert);
		} else {
			// 수강생은 wiz_member 한 테이블로 관리한다. 예전에는 여기서 usert 에 넣어 목록·로그인 어디에도 나오지 않는 계정이 생겼다.
			// 신규 가입은 학생 사이트 회원가입 또는 재원생 엑셀 업로드(둘 다 wiz_member)로만 받는다.
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
					"수강생 신규 등록은 학생 사이트 회원가입 또는 재원생 엑셀 업로드로 진행하세요.");
		}

		return "redirect:studentList";

	}

	/* 수강생 상세 */
	@RequestMapping(value = "/studentRead")
	public String studentRead(HttpServletRequest request, usert usert, ModelMap modelMap, UsertVO uvo) {

		String userid = "";
		if (request.getParameter("userid") != null) {
			userid = request.getParameter("userid");
		}

		uvo = usertSvc.selectUserHong(userid);

		List<?> listqna = usertSvc.selUserQna(usert.getUserid());
		modelMap.addAttribute("listqna", listqna);

		List<?> listview = usertSvc.selectUserMile(usert.getUserid());
		modelMap.addAttribute("listview", listview);

		List<?> suclist = usertSvc.selVwcosinfo(userid);
		modelMap.addAttribute("suclist", suclist);

		List<?> examlist = usertSvc.selExaminfo(userid);
		modelMap.addAttribute("examlist", examlist);
		modelMap.addAttribute("lmsActivity", lmsStudentActivityService.byUserid(userid));
		modelMap.addAttribute("myPage", lmsStudentMypageService.byUserid(userid));

		modelMap.addAttribute("cvo", uvo);

		List<CourseVO> bblist = courseSvc.selBBBinfo(usert.getUserid());
		modelMap.addAttribute("bblist", bblist);

		return "usert/detail";
	}

	/* 회원 목록 */
	@RequestMapping(value = "/studentList")
	public String studentList(SearchVO searchVO, HttpServletRequest request, usertExample userExample,
			ModelMap modelMap, HttpSession session) {

		String signout = "회원";
		if (request.getParameter("signout") != null) {
			signout = request.getParameter("signout");
		}

		userExample.setSignout(signout);

		userExample.pageCalculate(usertSvc.selectCountByUsertypecode(userExample));
		List<UsertVO> studentList = usertSvc.selUserlistKh(userExample);

		modelMap.addAttribute("studentList", studentList);
		modelMap.addAttribute("searchVO", userExample);

		List<CourseVO> bblist = courseSvc.selBBB();
		modelMap.addAttribute("bblist", bblist);

		/* 권한 설정 */
		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("usert/studentList");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "usert/studentList";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/userStSrch")
	public String userStSrch(HttpServletRequest request, usertExample userExample, ModelMap modelMap,
			UsercodeExample codeExample) {

		List<UsertVO> ulist = usertSvc.selectUserStSrch(request.getParameter("username"));
		modelMap.addAttribute("ulist", ulist);

		return "course/vwpopupuser2";
	}

	@RequestMapping(value = "/UserPwEncUpdate")
	public String UserPwEncUpdate(HttpServletRequest request, usertExample userExample, ModelMap modelMap,
			UsercodeExample codeExample, usert usert) {

		usert.setUserid(request.getParameter("userid"));
		usert.setUsername(request.getParameter("username"));

		String mobile = "";
		if (request.getParameter("mobile") != null) {
			mobile = request.getParameter("mobile");
		}

		UUID one = UUID.randomUUID();
		String onestr = "H" + one.toString().substring(1, 8) + "!";

		usert.setUserpw(onestr);

		usertSvc.UserPwEncUpdate(usert);

		String val = "회원의 비번을 [" + onestr + "] 으로 갱신했습니다.";

		modelMap.addAttribute("val", val);

		return "common/dummy2";
	}

	/* 관리자 목록 */
	@RequestMapping(value = "/staffList")
	public String staffList(usertExample example, ModelMap modelMap) {
		example.pageCalculate(usertSvc.countAllStaff(example));
		List<?> listview = usertSvc.selectAllStaff(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "usert/staffList";
	}

	/* 관리자 상세 */
	@RequestMapping(value = "/staffRead")
	public String staffRead(@RequestParam("userid") String userid, ModelMap modelMap) {

		UsertVO staffVO = usertSvc.selectStaffBySn(userid);

		List<UsercodeVO> usercodeList = usercodeSvc.selUserAdmin();
		List<etcgo> etcgoList = etcgoSvc.selectAll();

		modelMap.addAttribute("usercodeList", usercodeList);
		modelMap.addAttribute("etcgoList", etcgoList);
		modelMap.addAttribute("staffVO", staffVO);

		return "usert/detailStaff";
	}

	@RequestMapping(value = "/staffForm")
	public String staffForm(UsertVO staffVO, ModelMap modelMap) {
		List<UsercodeVO> usercodeList = usercodeSvc.selectByCode2("회원종류");
		List<etcgo> etcgoList = etcgoSvc.selectAll();

		modelMap.addAttribute("usercodeList", usercodeList);
		modelMap.addAttribute("etcgoList", etcgoList);
		modelMap.addAttribute("staffVO", staffVO);

		return "usert/staffForm";
	}

	/* 관리자 등록 */
	@RequestMapping(value = "usertSave")
	public String usertSave(HttpServletRequest request, UsertVO staffVO) {
		staffVO.setRegdate(new Date().toString());

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		if (!"".equals(sn)) {
			usertSvc.updateStaff(staffVO);
		} else {
		
			usertSvc.insertStaff(staffVO);
		}

		return "redirect:staffList";
	}

	@RequestMapping(value = "/staffDelete")
	public String staffDelete(@RequestParam("sn") String sn) {
		usertSvc.deleteByPrimaryKey(Integer.parseInt(sn));

		return "redirect:staffList";
	}

	@RequestMapping(value = "/tutorSave")
	public String tutorSave(usertExample example, HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		String sha256 = "";

		if (!"".equals(sn)) {
			usertSvc.updateByPrimaryKey(usert);
		} else {

			try {
				sha256 = LeftMenuUtil.sha256(usert.getUserpw());
			} catch (NoSuchAlgorithmException e) {

			}

			usert.setUserpw(sha256);
			usertSvc.insert(usert);
		}

		return "redirect:tutorList";

	}

	@RequestMapping(value = "/tutorRead")
	public String tutorRead(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		usert = usertSvc.selectByPrimaryKey(Integer.parseInt(sn));

		List<?> listview = usertSvc.selTtLecList(usert.getUserid());

		modelMap.addAttribute("listview", listview);

		modelMap.addAttribute("cvo", usert);

		return "usert/detail2";
	}

	@RequestMapping(value = "/studentRead2")
	public String studentRead2(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String uid = "";
		if (request.getParameter("uid") != null) {
			uid = request.getParameter("uid");
		}

		usert = usertSvc.selectByPrimaryKeyUid(uid);

		List<?> listview = usertSvc.selUserLike(usert.getUserid());

		List<?> suclist = usertSvc.selVwcosinfo(usert.getUserid());

		modelMap.addAttribute("listview", listview);

		modelMap.addAttribute("suclist", suclist);

		modelMap.addAttribute("cvo", usert);

		List<CourseVO> seletc = courseSvc.selETC();
		modelMap.addAttribute("seletc", seletc);

		return "usert/detailuserid";
	}

	@RequestMapping(value = "/schterRead")
	public String schterRead(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usert = usertSvc.selectByPrimaryKey(Integer.parseInt(sn));

		if (usert.getSchoolunivfk() == 0) {
			usert.setElsname("지정학교없음");
		} else {

		}

		modelMap.addAttribute("usert", usert);

		return "usert/detail3";
	}

	@RequestMapping(value = "/ddhumanRead")
	public String ddhumanRead(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usert = usertSvc.selectByPrimaryKey2(Integer.parseInt(sn));

		if (usert.getEtcgosn().equals("") || usert.getEtcgosn().equals("0")) {
			usert.setElsname("지정기관없음");
		} else {

		}

		modelMap.addAttribute("usert", usert);

		return "usert/detail4";
	}

	@RequestMapping(value = "/tutorDelete")
	public String tutorDelete(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usertSvc.deleteByPrimaryKey(Integer.parseInt(sn));

		return "redirect:tutorList";
	}

	/* 회원 탈퇴 - 정보 무력화 */
	@RequestMapping(value = "/studentSignOut")
	public String studentSignOut(HttpServletRequest request, usert usert, ModelMap modelMap) {

		usertSvc.studentSignOut(usert);

		return "redirect:studentList";
	}

	@RequestMapping(value = "/studentDelete")
	public String studentDelete(HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usertSvc.deleUserMember(Integer.parseInt(sn));

		return "redirect:studentList";
	}

	@RequestMapping(value = "/schterList")
	public String schterList(usertExample example, ModelMap modelMap) {

		example.setUsertype("SC");

		example.pageCalculate(usertSvc.countByExample(example)); // startRow, endRow

		List<?> listview = usertSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "usert/list3";
	}

	@RequestMapping(value = "/studentForm")
	public String studentForm(HttpServletRequest request, usert usert, ModelMap modelMap) {

		modelMap.addAttribute("usert", usert);

		return "usert/detail";
	}

	@RequestMapping(value = "/tutorForm")
	public String tutorForm(HttpServletRequest request, usert cvo, ModelMap modelMap) {

		modelMap.addAttribute("cvo", cvo);

		return "usert/detail2";
	}

	@RequestMapping(value = "/schterForm")
	public String schterForm(HttpServletRequest request, usert usert, ModelMap modelMap) {

		modelMap.addAttribute("usert", usert);

		return "usert/detail3";
	}

	@RequestMapping(value = "/ddhumanForm")
	public String ddhumanForm(HttpServletRequest request, usert usert, ModelMap modelMap) {

		modelMap.addAttribute("usert", usert);

		return "usert/detail4";
	}

	@RequestMapping(value = "/ddhumanSave")
	public String ddhumanSave(usertExample example, HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usert.setUsertype("DD");

		if (!"".equals(sn)) {
			usertSvc.updateByPrimaryKey(usert);
		} else {

			usertSvc.insertSchTer(usert);
		}

		return "redirect:ddhumanList";

	}

	@RequestMapping(value = "/ddhumanList")
	public String ddhumanList(usertExample example, ModelMap modelMap) {

		example.setUsertype("DD");

		example.pageCalculate(usertSvc.countByExample(example)); // startRow, endRow

		List<?> listview = usertSvc.selectByExample2(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "usert/list4";
	}

	@RequestMapping(value = "/schterSave")
	public String schterSave(usertExample example, HttpServletRequest request, usert usert, ModelMap modelMap) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		usert.setUsertype("SC");

		if (!"".equals(sn)) {
			usertSvc.updateByPrimaryKey(usert);
		} else {

			usertSvc.insertSchTer(usert);
		}

		return "redirect:schterList";

	}

	@RequestMapping(value = "/tutorExcel", method = { RequestMethod.GET, RequestMethod.POST })
	public String tutorExcel2(usertExample userExample, usert usert, ModelMap modelMap, HttpServletResponse response)
			throws IOException {

		userExample.setUsertypecode("TT");

		List<UsertVO> listview = usertSvc.selectByUsertypecode(userExample);

		modelMap.addAttribute("listview", listview);
		return "usert/excel2";

	}

	/* 학생회원 엑셀 다운로드 */
	@RequestMapping(value = "/studentExcel", method = { RequestMethod.GET, RequestMethod.POST })
	public String studentExcel2(usertExample userExample, usert usert, ModelMap modelMap, HttpServletResponse response)
			throws IOException {

		List<UsertVO> listview = usertSvc.selUserExcelKh(userExample);
		modelMap.addAttribute("listview", listview);
		return "usert/excel";

	}

	@RequestMapping(value = "/login")
	public String userLogin(usert usert, HttpServletRequest request, ModelMap modelMap, HttpSession session) {

		com.ultarischool.usert.usert getuser = new com.ultarischool.usert.usert();

		if (usertSvc.selectLoginHtt(usert) != null) {
			getuser = usertSvc.selectLoginHtt(usert);

			session.setAttribute("USERID", getuser.getUserid());
			session.setAttribute("USERTYPE", getuser.getUsertypecode());

			return "redirect:/statdash";

		} else {

			return "usert/loginfail";
		}

	}

	@RequestMapping(value = "/logout")
	public String userLogout(usert usert, HttpServletRequest request, ModelMap modelMap, HttpSession session) {

		session.invalidate();
		return "usert/login";

	}

	@RequestMapping(value = "/loginView")
	public String userLoginView() {

		return "usert/login";

	}

}
