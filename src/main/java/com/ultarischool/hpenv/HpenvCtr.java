package com.ultarischool.hpenv;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HpenvCtr {

	@Autowired
	private HpenvSvc hpenvSvc;

	@RequestMapping(value = "/hpenvList")
	public String hpenvList(hpenvExample example, ModelMap modelMap) {

		example.pageCalculate(hpenvSvc.countByExample(example)); // startRow, endRow

		List<?> listview = hpenvSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "hpenv/list";
	}

	@RequestMapping(value = "/hpenvForm")
	public String hpenvForm(HttpServletRequest request, hpenvExample example, ModelMap modelMap, hpenv cvo) {

		List<?> selcc = hpenvSvc.selCmsCode();

		modelMap.addAttribute("selcc", selcc);

		List<hpenv> seletc = hpenvSvc.selETC();

		modelMap.addAttribute("seletc", seletc);

		String warn = "-";
		modelMap.addAttribute("warn", warn);

		return "hpenv/detail";
	}

	@RequestMapping(value = "/hpenvRead")
	public String hpenvRead(HttpServletRequest request, hpenvExample example, ModelMap modelMap, hpenv cvo) {

		List<?> selcc = hpenvSvc.selCmsCode();

		cvo = hpenvSvc.selectByPrimaryKey(Integer.parseInt(request.getParameter("sn")));

		modelMap.addAttribute("selcc", selcc);

		List<hpenv> seletc = hpenvSvc.selETC();

		modelMap.addAttribute("seletc", seletc);

		modelMap.addAttribute("cvo", cvo);

		String warn = "-";
		modelMap.addAttribute("warn", warn);

		return "hpenv/detail";
	}

	@RequestMapping(value = "/hpenvSave", method = { RequestMethod.POST })
	public String hpenvSv(hpenvExample example, ModelMap modelMap, hpenv cvo, RedirectAttributes redirectAttributes) {

		String rtn = "redirect:hpenvList";
		String warn = "-";

		if (cvo.getSn() != null) {
			hpenvSvc.updateByPrimaryKeySelective(cvo);

		} else {

			hpenv cvotemp = null;
			cvotemp = hpenvSvc.selectCvoUniq(cvo);

			if (cvotemp != null) {

				rtn = "redirect:hpenvForm";
				warn = "입력데이타가중복됩니다.";
				redirectAttributes.addAttribute("warn", warn);

			} else {

				hpenvSvc.insert(cvo);
				rtn = "redirect:hpenvList";

			}

		}

		return rtn;

	}

	@RequestMapping(value = "/hpenvDelete")
	public String hpenvDelete(hpenvExample example, ModelMap modelMap, hpenv cvo) {

		hpenvSvc.hpenvChildDelete(cvo);
		hpenvSvc.hpenvDelete(cvo);

		return "redirect:hpenvList";
	}

	@RequestMapping(value = "/hpenv2List")
	public String hpenv2List(HttpServletRequest request, hpenvExample example, ModelMap modelMap) {

		String code2 = "0";
		hpenv hptemp = null;
		List<?> listview = null;

		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");
			hptemp = hpenvSvc.selectByPrimaryKey(Integer.parseInt(code2));

			if (hptemp.getCspk().equals("1")) {
				example.pageCalculate(hpenvSvc.countByExampleLine(Integer.parseInt(code2)));
				listview = hpenvSvc.selectByExampleLine(Integer.parseInt(code2));
			}

			if (hptemp.getCspk().equals("2")) {
				example.pageCalculate(hpenvSvc.countByExampleLinePkg(Integer.parseInt(code2)));
				listview = hpenvSvc.selectByExampleLinePkg(Integer.parseInt(code2));
			}

		}

		example.setCode2(code2);

		List<?> courseList = hpenvSvc.selListCmsBig();

		modelMap.addAttribute("courseList", courseList);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		return "hpenv/list2";
	}

	@RequestMapping(value = "/hpenv2Del")
	public String PackCosDel(HttpServletRequest request, ModelMap modelMap, hpenv hpv) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		hpv.setCosid2(Integer.parseInt(sn));
		hpv.setCmsbid2(Integer.parseInt(code2));

		hpenvSvc.delhpenv2(hpv);

		return "common/dummy";
	}

	@RequestMapping(value = "/hpenv2Form")
	public String hpenv2Form(HttpServletRequest request, ModelMap modelMap, hpenv cvo, hpenvExample example) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		hpenv packinfo = hpenvSvc.selCmbTitle(Integer.parseInt(code2));
		packinfo.setSn(Integer.parseInt(code2));
		modelMap.addAttribute("packinfo", packinfo);

		cvo.setSn(0);
		modelMap.addAttribute("cvo", cvo);
		List<hpenv> courseList = null;

		String whatcspk = "";

		if (packinfo.getCspk().equals("1")) {
			courseList = hpenvSvc.selectAllCourseForPck();
			whatcspk = "과정";
		}

		if (packinfo.getCspk().equals("2")) {
			courseList = hpenvSvc.selectAllPckForCms();
			whatcspk = "패키지";
		}

		modelMap.addAttribute("whatcspk", whatcspk);

		modelMap.addAttribute("courseList", courseList);

		return "hpenv/cmsform";
	}

	@RequestMapping(value = "/hpenv2Save")
	public String hpenv2Save(HttpServletRequest request, ModelMap modelMap, RedirectAttributes redirect, hpenv cvo,
			hpenvExample example) {

		String cmsbigid = "0";
		if (request.getParameter("cmsbigid") != null) {
			cmsbigid = request.getParameter("cmsbigid");
		}
		String cosid = "0";
		if (request.getParameter("cosid") != null) {
			cosid = request.getParameter("cosid");
		}
		String ord = "0";
		if (request.getParameter("ord") != null) {
			ord = request.getParameter("ord");
		}

		String cspktype = "1";
		if (request.getParameter("cspktype") != null) {
			cspktype = request.getParameter("cspktype");
		}

		cvo.setCmsbigid2(Integer.parseInt(cmsbigid));
		cvo.setCosid2(Integer.parseInt(cosid));
		cvo.setOrd2(Integer.parseInt(ord));
		cvo.setCspktype(cspktype);

		hpenvSvc.insertCmsCos(cvo);

		redirect.addAttribute("code2", cmsbigid);

		return "redirect:hpenv2List";
	}

	@RequestMapping(value = "/hpenv2Up")
	public String hpenv2Up(HttpServletRequest request, ModelMap modelMap, hpenv hpv) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String ord = "0";
		if (request.getParameter("ord") != null) {
			ord = request.getParameter("ord");

		}

		hpv.setCosid2(Integer.parseInt(sn));
		hpv.setCmsbid2(Integer.parseInt(code2));
		hpv.setOrd(Integer.parseInt(ord));

		if (Integer.parseInt(ord) > 1) {
			hpenvSvc.hpenv2Up(hpv);
		}

		return "common/dummy";
	}

	@RequestMapping(value = "/hpenv2Down")
	public String hpenv2Down(HttpServletRequest request, ModelMap modelMap, hpenv hpv) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String ord = "0";
		if (request.getParameter("ord") != null) {
			ord = request.getParameter("ord");

		}

		int mxord = 0;
		mxord = hpenvSvc.hpenvMaxOrd(Integer.parseInt(code2));

		hpv.setCosid2(Integer.parseInt(sn));
		hpv.setCmsbid2(Integer.parseInt(code2));
		hpv.setOrd(Integer.parseInt(ord));

		if (Integer.parseInt(ord) <= mxord) {
			hpenvSvc.hpenv2Down(hpv);
		}

		return "common/dummy";
	}

	@RequestMapping(value = "/hpenvUp")
	public String hpenvUp(HttpServletRequest request, ModelMap modelMap, hpenv hpv) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		@SuppressWarnings("unused")
		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String ord = "0";
		if (request.getParameter("ord") != null) {
			ord = request.getParameter("ord");

		}

		hpv.setSn(Integer.parseInt(sn));

		hpv.setOrd(Integer.parseInt(ord));

		if (Integer.parseInt(ord) > 1) {
			hpenvSvc.hpenvUp(hpv);
		}

		return "common/dummy";
	}

	@RequestMapping(value = "/hpenvDown")
	public String hpenvDown(HttpServletRequest request, ModelMap modelMap, hpenv hpv) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		@SuppressWarnings("unused")
		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		String ord = "0";
		if (request.getParameter("ord") != null) {
			ord = request.getParameter("ord");

		}

		int mxord = 0;
		mxord = hpenvSvc.cmsbMaxOrd(0);

		hpv.setSn(Integer.parseInt(sn));

		hpv.setOrd(Integer.parseInt(ord));

		if (Integer.parseInt(ord) <= mxord) {
			hpenvSvc.hpenvDown(hpv);
		}

		return "common/dummy";
	}

}
