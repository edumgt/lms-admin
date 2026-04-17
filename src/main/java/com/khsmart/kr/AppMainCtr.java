package com.khsmart.kr;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.UUID;

@Controller
public class AppMainCtr {
	
	@Autowired
	private AppMainSvc asvc;

	@RequestMapping(value = "/")
	public String userLoginView2() {

		return "usert/login";

	}

	@RequestMapping(value = "/nhn1")
	public String nhn1(ModelMap modelMap) {
		
		String tmp = "";
		UUID one = UUID.randomUUID();
		tmp = one.toString().replace("-","").substring(1,12);
		
		modelMap.addAttribute("tmp", tmp);
		return "usert/nhn1";
	}

	@RequestMapping(value = "/q")
	public String examrslt(HttpServletRequest request, ModelMap modelMap) {
		String uuid = "";
		uuid = request.getParameter("u");

		modelMap.addAttribute("uuid", uuid);

		return "usert/qrslt";
	}

	@RequestMapping(value = "/kko2")
	public String kko2() {

		return "usert/k1";
	}
	
	@RequestMapping(value = "/error404")
	public String error404(HttpServletRequest request) {
		String ipaddr = "";
		ipaddr = request.getRemoteAddr();
		asvc.insError404(ipaddr);
		return "usert/error404";
	}

}