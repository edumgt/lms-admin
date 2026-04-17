package com.ultarischool.sms;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
public class SmsCtr {
	
	

	@Autowired
	private SmsSvc smsSvc;

	@RequestMapping(value = "/smsList")
	public String hpbannerList(HttpServletRequest request, smsExample example, ModelMap modelMap) {

		

		String title = "";
		if (request.getParameter("title") != null) {
			title = request.getParameter("title");

		}

		String gubun = "";
		if (request.getParameter("gubun") != null) {
			gubun = request.getParameter("gubun");

		}

		String memo = "";
		if (request.getParameter("memo") != null) {
			memo = request.getParameter("memo");

		}
		
		String wdate = "";
		if (request.getParameter("wdate") != null) {
			wdate = request.getParameter("wdate");

		}

		
		example.setGubun(gubun);
		example.setTitle(title);
		example.setWdate(wdate);
		example.setMemo(memo);
		
		
		
		
		example.pageCalculate(smsSvc.countByExample(example));

		List<?> listview = smsSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "sms/list";
	}

	@RequestMapping(value = "/smsForm")
	public String smsForm(smsExample example, ModelMap modelMap) {

		return "sms/detail";
	}

	@RequestMapping(value = "/smsRead")
	public String hpbannerRead(HttpServletRequest request, sms sms, smsExample example,
			ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		sms = smsSvc.selectByPrimaryKey(Integer.parseInt(sn));

		modelMap.addAttribute("sms", sms);
		return "sms/detail";
	}

	@RequestMapping(value = "/smsSave")
	public String smsSave(HttpServletRequest request,sms sms, smsExample example, ModelMap modelMap) {

		if (sms.getSn() != null) {
			smsSvc.updateByPrimaryKey(sms);
		} else {
			smsSvc.insert(sms);
		}

		return "redirect:smsList";
	}

	@RequestMapping(value = "/smsDelete")
	public String hpbannerDelete(HttpServletRequest request,smsExample example, ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		smsSvc.deleteByPrimaryKey(Integer.parseInt(sn));
		
		return "redirect:smsList";
	}

}
