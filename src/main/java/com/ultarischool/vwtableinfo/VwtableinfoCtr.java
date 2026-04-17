package com.ultarischool.vwtableinfo;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.StatSvc;

import edumgt.common.util.SearchVO;

import java.text.SimpleDateFormat;

import jakarta.servlet.http.HttpSession;

@Controller
public class VwtableinfoCtr {

	@Autowired
	private VwtableinfoSvc vwtableinfoSvc;

	@Autowired
	private StatSvc statSvc;

	@RequestMapping(value = "/statdash")
	public String MainStatDash(vwtableinfoExample example, vwtableinfo mvo, HttpServletRequest request,
			ModelMap modelMap, HttpSession session, SearchVO searchVO) {

		mvo = vwtableinfoSvc.selectMainDashBoard();
		modelMap.addAttribute("mvo", mvo);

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

		String indate3 = "0";
		if (request.getParameter("indate3") != null) {
			indate3 = request.getParameter("indate3");
		}

		String indate4 = "1000";
		if (request.getParameter("indate4") != null) {
			indate4 = request.getParameter("indate4");
		}

		searchVO.setIndate1(indate3);

		searchVO.setIndate2(indate4);

		List<?> listview22 = statSvc.selectMonthlyStatistics2(searchVO);

		modelMap.addAttribute("listview22", listview22);
		modelMap.addAttribute("searchVO", searchVO);

		List<?> listview33 = statSvc.selectAreaCusStat();

		modelMap.addAttribute("listview33", listview33);

		return "vwtableinfo/list2";

	}

	/*
	 * @RequestMapping(value = "/vwtableinfoList") public String
	 * codetList(HttpServletRequest request, vwtableinfoExample example, ModelMap
	 * modelMap, vwtableinfo vwtableinfo) {
	 * 
	 * List<?> listrel3 = vwtableinfoSvc.selectListTb();
	 * modelMap.addAttribute("listrel3", listrel3);
	 * 
	 * String tablename = ""; if (request.getParameter("tablename") != null) {
	 * tablename = request.getParameter("tablename");
	 * 
	 * }
	 * 
	 * example.setTablename(tablename);
	 * 
	 * List<?> listview = null;
	 * 
	 * example.setDisplayRowCount(20);
	 * example.pageCalculate(vwtableinfoSvc.countByExample(example)); listview =
	 * vwtableinfoSvc.selectByExample(example);
	 * 
	 * modelMap.addAttribute("listview", listview);
	 * modelMap.addAttribute("searchVO", example);
	 * 
	 * return "vwtableinfo/list"; }
	 */

	public static Date addMonth(Date date, int months) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.MONTH, months);
		return cal.getTime();
	}

}
