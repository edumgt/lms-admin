package com.ultarischool.etcgo;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.Member1Svc;

import edumgt.common.util.SearchVO;

@Controller
public class EtcgoCtr {

	@Autowired
	private EtcgoSvc etcgoSvc;
	@Autowired
	private Member1Svc member1Svc;

	/* 보호자,단체 목록 */
	@RequestMapping(value = "/etcgoList")
	public String schoolList(SearchVO searchVO,etcgoExample example, ModelMap modelMap, etcgo etcgo, HttpServletRequest request,HttpSession session) {

		try {

			if (etcgo.getElsname() != null || !etcgo.getElsname().equals("")) {
				example.setElsname(etcgo.getElsname());
			}

		} catch (java.lang.NullPointerException ne) {
		}

		etcgoSvc.insParentKh();
		
		example.pageCalculate(etcgoSvc.countByExample(example));
		List<?> listview = etcgoSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("etcgo/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "etcgo/list";

		} else {

			return "common/Permi";
		}
		
	}

	@RequestMapping(value = "/etcgoForm")
	public String schoolForm(etcgoExample example, ModelMap modelMap, etcgo etcgo, HttpServletRequest request) {

		modelMap.addAttribute("example", example);

		return "etcgo/detail";
	}

	/* 보호자 상세 */
	@RequestMapping(value = "/etcgoRead")
	public String etcgoRead(etcgoExample example, ModelMap modelMap, etcgo etcgo, HttpServletRequest request) {

		modelMap.addAttribute("example", example);

		String sn = request.getParameter("sn");
		etcgo = etcgoSvc.selectByPrimaryKey(Integer.parseInt(sn));

		modelMap.addAttribute("etcgo", etcgo);

		return "etcgo/detail";
	}

	@RequestMapping(value = "/etcgoSave")
	public String schoolSave(HttpServletRequest request, etcgo etcgo, ModelMap modelMap, etcgoExample example) {

		if (etcgo.getSn() != null) {
			etcgoSvc.updateByPrimaryKey(etcgo);
		} else {
			etcgoSvc.insert(etcgo);
		}

		return "redirect:etcgoList";

	}

	@RequestMapping(value = "/etcgoDelete")
	public String etcgoDelete(HttpServletRequest request, etcgo etcgo, ModelMap modelMap, etcgoExample example) {

		etcgoSvc.deleteByPrimaryKey(etcgo.getSn());

		return "redirect:etcgoList";
	}

	@RequestMapping(value = "/etcgoExcel")
	public String schoolex(etcgoExample example, ModelMap modelMap, etcgo etcgo, HttpServletRequest request) {

		List<?> listview = etcgoSvc.selectAll();

		modelMap.addAttribute("listview", listview);

		return "etcgo/excel";
	}

}
