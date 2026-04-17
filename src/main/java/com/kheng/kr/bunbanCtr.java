package com.kheng.kr;

import java.time.DayOfWeek;
import java.time.LocalDate;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import edumgt.common.util.SearchVO;

@Controller
public class bunbanCtr {

	@Autowired
	private bunbanSvc bSvc;

	/* 분반 목록 */
	@RequestMapping(value = "/bunbanList")
	public String bunbanList(SearchVO searchVO, ModelMap modelMap) {

		searchVO.pageCalculate(bSvc.selectCoupon1Count(searchVO)); // startRow, endRow

		List<?> listview = bSvc.selectCoupon1List(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "bunban/bunbanList";
	}

	@RequestMapping(value = "/bunbanForm")
	public String bunbanForm(HttpServletRequest request, ModelMap modelMap) {

		return "bunban/bunbanForm";
	}

	/* 분반 상세 보기 */
	@RequestMapping(value = "/bunbanRead")
	public String bunbanRead(HttpServletRequest request, ModelMap modelMap) {
		String cu_no = request.getParameter("cu_no");
		String searchType = request.getParameter("searchType");
		String searchKeyword = request.getParameter("searchKeyword");

		String orderKeyword = "";
		if (request.getParameter("orderKeyword") != null) {
			orderKeyword = request.getParameter("orderKeyword");
		}

		@SuppressWarnings("unused")
		String page = "1";
		if (request.getParameter("page") != null) {
			page = request.getParameter("page");
		} else {
		}

		List<?> listuser1 = bSvc.selbunuser1(cu_no);
		List<?> listuser2 = bSvc.selbunuser2(cu_no);

		
		List<?> listlec1 = bSvc.selbunlec1(cu_no);
		List<?> listlec2 = bSvc.selbunlec2(cu_no);
		
		edumgt.common.util.SearchVO searchVO = new edumgt.common.util.SearchVO();
		searchVO.setOrderKeyword(orderKeyword);
		searchVO.setSearchType(searchType);
		searchVO.setSearchKeyword(searchKeyword);

		edumgt.common.util.PageVO pageVO = new edumgt.common.util.PageVO();
		pageVO.setPage(1);

		bunbanVO bInfo = bSvc.selectBunbanOne(cu_no);

		bInfo.getCu_opt1().replace(",", "");

		modelMap.addAttribute("bInfo", bInfo);

		modelMap.addAttribute("searchVO", searchVO);
		modelMap.addAttribute("pageVO", pageVO);

		modelMap.addAttribute("listuser1", listuser1);
		modelMap.addAttribute("listuser2", listuser2);
		
		modelMap.addAttribute("listlec1", listlec1);
		modelMap.addAttribute("listlec2", listlec2);
		
		
		List<?> bblist = bSvc.selBunbanBBs(cu_no);
		modelMap.addAttribute("bblist", bblist);

		return "bunban/bunbanRead";

	}
	
	@RequestMapping(value = "/bbBbsSave")
	public String bbBbsSave(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		bSvc.bbBbsSave(bInfo);

		return "common/dummy";
	}
	
	@RequestMapping(value = "/bbBbsDel")
	public String bbBbsDel(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		bSvc.bbBbsDel(bInfo.getSn());

		return "common/dummy";
	}

	@RequestMapping(value = "/updBunBan1")
	public String updBunBan1(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		String cu_no = "";
		if (request.getParameter("cu_no") != null) {
			cu_no = request.getParameter("cu_no");
		}

		String[] chk1 = request.getParameterValues("chk1");

		for (int i = 0; i < chk1.length; i++) {
			bInfo.setSkin(cu_no);
			bInfo.setAgreement(chk1[i]);
			bSvc.insBUmeminfo(bInfo);

		}

		return "common/dummy";
	}

	@RequestMapping(value = "/updBunBan2")
	public String updBunBan2(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		String cu_no = "";
		if (request.getParameter("cu_no") != null) {
			cu_no = request.getParameter("cu_no");
		}

		String[] chk1 = request.getParameterValues("chk1");

		for (int i = 0; i < chk1.length; i++) {
			bInfo.setSkin(cu_no);
			bInfo.setAgreement(chk1[i]);
			bSvc.delBUmeminfo(bInfo);
			bSvc.delBUsugang(bInfo);

		}

		return "common/dummy";
	}
	
	@RequestMapping(value = "/updBunBan3")
	public String updBunBan3(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		String cu_no = "";
		if (request.getParameter("cu_no") != null) {
			cu_no = request.getParameter("cu_no");
		}

		String[] chk1 = request.getParameterValues("chk1");

		for (int i = 0; i < chk1.length; i++) {
			bInfo.setSkin(cu_no);
			bInfo.setAgreement(chk1[i]);
			bSvc.insBUotherinfo(bInfo);

		}

		return "common/dummy";
	}
	
	@RequestMapping(value = "/updBunBan4")
	public String updBunBan4(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {
		String cu_no = "";
		if (request.getParameter("cu_no") != null) {
			cu_no = request.getParameter("cu_no");
		}

		String[] chk1 = request.getParameterValues("chk1");

		for (int i = 0; i < chk1.length; i++) {
			bInfo.setSkin(cu_no);
			bInfo.setAgreement(chk1[i]);
			bSvc.delBUotherinfo(bInfo);

		}

		return "common/dummy";
	}

	public static List<LocalDate> getDatesBetweenTwoDates(LocalDate startDate, LocalDate endDate) {
		int numOfDaysBetween = (int) ChronoUnit.DAYS.between(startDate, endDate);
		return IntStream.iterate(0, i -> i + 1).limit(numOfDaysBetween).mapToObj(i -> startDate.plusDays(i))
				.collect(Collectors.toList());
	}

	@RequestMapping(value = "/bunbanSave")
	public String bunbanSave(HttpServletRequest request, bunbanVO bInfo, ModelMap modelMap) {

		String cu_use_day = "";
		if (request.getParameter("cu_use_day") != null) {
			cu_use_day = request.getParameter("cu_use_day");
		}

		String cu_use_time = "";
		if (request.getParameter("cu_use_time") != null) {
			cu_use_time = request.getParameter("cu_use_time");
		}
		String dayofweek[] = { "0", "0", "0", "0", "0", "0", "0" };
		String dayofweektmp = "";
		if (request.getParameterValues("dayofweek") != null) {
			dayofweek = request.getParameterValues("dayofweek");

		}

		String cu_no = "";
		if (request.getParameter("cu_no") != null) {
			cu_no = request.getParameter("cu_no");
		}

		String cu_memo = "";
		if (request.getParameter("cu_memo") != null) {
			cu_memo = request.getParameter("cu_memo");
		}

		for (int i = 0; i < dayofweek.length; i++) {
			dayofweektmp = dayofweektmp + "," + dayofweek[i];
		}

		bInfo.setCu_opt3(dayofweektmp);

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-d");
		LocalDate startDate = LocalDate.parse(cu_use_day, formatter);
		LocalDate endDate = LocalDate.parse(cu_use_time, formatter);

		// List<LocalDate> datetext = getDatesBetweenTwoDates(startDate, endDate);
		// 앞에서 소개한 DayOfWeek 객체를 사용해서 요일을 가져올 때는 1은 월요일, 7은 일요일입니다.

		bunbanVO vbo = new bunbanVO();

		bSvc.delCalBunSche(cu_no);

		for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
			DayOfWeek dayOfWeek = d.getDayOfWeek();
			String dayOfWeekNumber = String.valueOf(dayOfWeek.getValue());

			for (int i = 0; i < dayofweek.length; i++) {

				if (dayofweektmp.indexOf(dayOfWeekNumber) > -1) {

					vbo.setYyyy(String.valueOf(d).substring(0, 4));
					vbo.setMm(String.valueOf(d).substring(5, 7));
					vbo.setDd(String.valueOf(d).substring(8, 10));
					vbo.setCu_no(cu_no);
					vbo.setCu_memo(cu_memo);

					if (bSvc.selCalBunSche(vbo) == 0) {

						bSvc.insCalBunSche(vbo);
					}
				}

			}
		}

		String searchType = request.getParameter("searchType");
		String searchKeyword = request.getParameter("searchKeyword");
		String orderKeyword = request.getParameter("orderKeyword");

		@SuppressWarnings("unused")
		String page = "1";
		if (request.getParameter("page") != null) {
			page = request.getParameter("page");
		} else {
		}

		bInfo.getCu_opt1().replace(",", "");
		bSvc.insertCoupon1(bInfo);

		edumgt.common.util.SearchVO searchVO = new edumgt.common.util.SearchVO();
		searchVO.setOrderKeyword(orderKeyword);
		searchVO.setSearchType(searchType);
		searchVO.setSearchKeyword(searchKeyword);

		edumgt.common.util.PageVO pageVO = new edumgt.common.util.PageVO();
		pageVO.setPage(1);

		if (cu_no.equals("")) {
			cu_no = bSvc.selectMaxBBNO();
		}

		bunbanVO couponInfo = bSvc.selectBunbanOne(cu_no);

		modelMap.addAttribute("couponInfo", couponInfo);

		modelMap.addAttribute("searchVO", searchVO);
		modelMap.addAttribute("pageVO", pageVO);

		return "redirect:/bunbanList";
	}

	/* 삭제 */
	@RequestMapping(value = "/bunbanDelete")
	public String bunbanDelete(HttpServletRequest request) {
		String cu_no = request.getParameter("cu_no");
		bSvc.deleteCoupon1One(cu_no);
		return "redirect:/bunbanList";
	}

}
