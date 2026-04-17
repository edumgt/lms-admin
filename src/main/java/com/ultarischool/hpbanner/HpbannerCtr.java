package com.ultarischool.hpbanner;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import edumgt.common.util.FileUtil;

@Controller
public class HpbannerCtr {

	@Autowired
	private HpbannerSvc hpbannerSvc;

	@RequestMapping(value = "/hpbannerList")
	public String hpbannerList(hpbannerExample example, ModelMap modelMap) {

		example.pageCalculate(hpbannerSvc.countByExample(example));

		List<?> listview = hpbannerSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "hpbanner/list";
	}

	@RequestMapping(value = "/hpbannerForm")
	public String hpbannerForm(hpbannerExample example, ModelMap modelMap) {

		return "hpbanner/detail";
	}

	@RequestMapping(value = "/hpbannerRead")
	public String hpbannerRead(HttpServletRequest request, hpbanner hpbanner, hpbannerExample example,
			ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		hpbanner = hpbannerSvc.selectByPrimaryKey(Integer.parseInt(sn));

		modelMap.addAttribute("hpbanner", hpbanner);
		return "hpbanner/detail";
	}

	@RequestMapping(value = "/hpbannerSave")
	public String hpbannerSave(HttpServletRequest request,hpbanner hpbanner, hpbannerExample example, ModelMap modelMap) {

		if (hpbanner.getSn() != null) {
			hpbannerSvc.updateByPrimaryKey(hpbanner);
		} else {
			hpbannerSvc.insert(hpbanner);
		}

		return "redirect:hpbannerList";
	}

	@RequestMapping(value = "/hpbannerDelete")
	public String hpbannerDelete(HttpServletRequest request,hpbannerExample example, ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		hpbannerSvc.deleteByPrimaryKey(Integer.parseInt(sn));
		
		return "redirect:hpbannerList";
	}
	
	@RequestMapping(value = "/slbannerList")
	public String slbannerList(hpbannerExample example, ModelMap modelMap) {

		example.pageCalculate(hpbannerSvc.countByExampleSLB(example));

		List<?> listview = hpbannerSvc.selectByExampleSLB(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "slbanner/list";
	}

	@RequestMapping(value = "/slbannerForm")
	public String slbannerForm(hpbannerExample example, ModelMap modelMap) {

		return "slbanner/detail";
	}

	@RequestMapping(value = "/slbannerRead")
	public String slbannerRead(HttpServletRequest request, hpbanner hpbanner, hpbannerExample example,
			ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		hpbanner = hpbannerSvc.selectByPrimaryKeySLB(Integer.parseInt(sn));

		modelMap.addAttribute("hpbanner", hpbanner);
		return "slbanner/detail";
	}

	@RequestMapping(value = "/slbannerSave")
	public String slbannerSave(HttpServletRequest request,hpbanner hpbanner, hpbannerExample example, ModelMap modelMap) {
		
		FileUtil fs = new FileUtil();

		if (!hpbanner.getImg1file().isEmpty() && (hpbanner.getImg1file().getSize() > 10)) {
			hpbanner.setImg1(fs.saveImgFile(request, hpbanner.getImg1file(), hpbanner.getImg1()));
		}

		if (hpbanner.getSn() != null) {
			hpbannerSvc.updateByPrimaryKeySLB(hpbanner);
		} else {
			hpbannerSvc.insertSLB(hpbanner);
		}

		return "redirect:slbannerList";
	}

	@RequestMapping(value = "/slbannerDelete")
	public String slbannerDelete(HttpServletRequest request,hpbannerExample example, ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}
		hpbannerSvc.deleteByPrimaryKeySLB(Integer.parseInt(sn));
		
		return "redirect:slbannerList";
	}

}
