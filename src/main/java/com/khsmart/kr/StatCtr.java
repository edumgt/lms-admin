package com.khsmart.kr;

import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import edumgt.common.util.LeftMenuUtil;
import edumgt.common.util.SearchVO;

@Controller
public class StatCtr {

	@Autowired
	private StatSvc statSvc;

	@RequestMapping(value = "/SmsTest")
	public String SmsTest(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		return "sms/sendtest";

	}

	@RequestMapping(value = "/SmsInput")
	public String SmsInput(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		int snListLength = 0;
		String phone = "";
		String names = "";

		if (request.getParameterValues("snList") != null) {
			snListLength = request.getParameterValues("snList").length;

			phone = request.getParameterValues("snList")[0].split("##")[0];

			names = request.getParameterValues("snList")[0].split("##")[1];
		}

		for (int i = 1; i < snListLength; i++) {
			phone = phone + "|" + request.getParameterValues("snList")[i].split("##")[0];
		}

		for (int i = 1; i < snListLength; i++) {
			names = names + "|" + request.getParameterValues("snList")[i].split("##")[1];
		}

		modelMap.addAttribute("phone", phone);
		modelMap.addAttribute("names", names);

		return "sms/send";

	}

	@RequestMapping(value = "/EmailInput")
	public String EmailInput(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		int snListLength = 0;
		String email = "";
		String names = "";

		if (request.getParameterValues("snList") != null) {
			snListLength = request.getParameterValues("snList").length;

			email = request.getParameterValues("snList")[0].split("##")[2];

			names = request.getParameterValues("snList")[0].split("##")[1];
		}

		for (int i = 1; i < snListLength; i++) {
			email = email + "|" + request.getParameterValues("snList")[i].split("##")[2];
		}

		for (int i = 1; i < snListLength; i++) {
			names = names + "|" + request.getParameterValues("snList")[i].split("##")[1];
		}

		modelMap.addAttribute("email", email);
		modelMap.addAttribute("names", names);

		return "sms/esend";

	}

	@RequestMapping(value = "/EmailSend")
	public String EmailSend(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		return "";

	}

	@RequestMapping(value = "/SmsSend")
	public String SmsSend(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		return "sms/send1";

	}

	@RequestMapping(value = "/MailTest")
	public String MailTest(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		return "common/mail";

	}

	@RequestMapping(value = "/SHA256Test")
	public String SHA256Test(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		String sha256 = "";
		try {
			sha256 = LeftMenuUtil.sha256("1111");
		} catch (NoSuchAlgorithmException e) {

		}

		modelMap.addAttribute("sha256", sha256);

		return "common/sha256";

	}

	/* 시험별 응시 생 분포 */
	@RequestMapping(value = "/AreaCusStat")
	public String acStat(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		List<?> listview = statSvc.selectAreaCusStat();

		modelMap.addAttribute("listview", listview);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("AreaCusStat.jsp");

		return "stat/AreaCusStat";

	}

	@RequestMapping(value = "/MonthlyStat1")
	public String MonthlyStatistics(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		String indate1 = "";
		if (request.getParameter("indate1") != null) {
			indate1 = request.getParameter("indate1");
		}

		String indate2 = "";
		if (request.getParameter("indate2") != null) {
			indate2 = request.getParameter("indate2");
		}

		Date date = new Date();
		SimpleDateFormat sdformat = new SimpleDateFormat("yyyyMM");
		Date before12Mon = addMonth(date, -12);
		Date before1Mon = addMonth(date, 1);
		String before12Months = sdformat.format(before12Mon);
		String before1Months = sdformat.format(before1Mon);

		if (indate1.equals("")) {
			searchVO.setIndate1(before12Months);
		} else {
			searchVO.setIndate1(indate1);
		}

		if (indate1.equals("")) {
			searchVO.setIndate2(before1Months);
		} else {
			searchVO.setIndate2(indate2);
		}

		List<?> listview = statSvc.selectMonthlyStatistics(searchVO);
		modelMap.addAttribute("listview", listview);

		List<?> listviewLeft = statSvc.selectMonthlyStatisticsLeft(searchVO);
		modelMap.addAttribute("listviewLeft", listviewLeft);

		modelMap.addAttribute("searchVO", searchVO);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("MonthlyStati.jsp");

		return "stat/MonthlyStati";

	}

	@RequestMapping(value = "/MonthlyStat2")
	public String MonthlyStatistics2(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, VmonthVO mvo,
			HttpSession session) {

		String indate1 = "0";
		if (request.getParameter("indate1") != null) {
			indate1 = request.getParameter("indate1");
		}

		String indate2 = "1000";
		if (request.getParameter("indate2") != null) {
			indate2 = request.getParameter("indate2");
		}

		searchVO.setIndate1(indate1);

		searchVO.setIndate2(indate2);

		List<?> listview = statSvc.selectMonthlyStatistics2(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("MonthlyStati2.jsp");

		return "stat/MonthlyStati2";

	}

	public static Date addMonth(Date date, int months) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.MONTH, months);
		return cal.getTime();
	}

}
