package com.ultarischool.usercode;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.khsmart.kr.Member1Svc;

import edumgt.common.util.SearchVO;

@Controller
public class UsercodeCtr {
	@Autowired
	private UsercodeSvc usercodeSvc;
	
	@Autowired
	private Member1Svc member1Svc;

	/* 코드 통합 테이블 목록 조회 */
	@RequestMapping(value = "/usercodeList")
	public String usercodeList(HttpServletRequest request, UsercodeExample example,
			ModelMap modelMap,HttpSession session, SearchVO searchVO) {
		String code1 = "";
		if (request.getParameter("code1") != null) {
			code1 = request.getParameter("code1");
		} else {
			code1 = "BBSINFO";
		}
		example.setCode2(code1);

		example.pageCalculate(usercodeSvc.countAll(example));
		List<UsercodeVO> code2List = usercodeSvc.selUnionCode(example);
		modelMap.addAttribute("code2List", code2List);
		List<UsercodeVO> listView = usercodeSvc.selectAll(example);
		modelMap.addAttribute("listView", listView);
		modelMap.addAttribute("searchVO", example);
		
		
		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("usercode/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "usercode/list";

		} else {

			return "common/Permi";
		}
		
		
	}

	/* 코드 정보 입력 */
	@RequestMapping(value = "/codetForm", method = { RequestMethod.GET, RequestMethod.POST })
	public String codetForm(HttpServletRequest request, UsercodeVO codet, ModelMap modelMap) {

		String code1 = "";
		if (request.getParameter("code1") != null) {
			code1 = request.getParameter("code1");
		}

		List<UsercodeVO> usercodeList = usercodeSvc.selectByCode1();
		modelMap.addAttribute("usercodeList", usercodeList);

		modelMap.addAttribute("codet", codet);

		modelMap.addAttribute("code1", code1);

		return "usercode/detail";
	}

	/* 코드 데이타 상세보기 */
	@RequestMapping(value = "/usercodeRead")
	public String usercodeRead(UsercodeExample example, HttpServletRequest request, UsercodeVO codet,
			ModelMap modelMap) {
		String idx = request.getParameter("idx");
		String code2 = request.getParameter("code2") == null ? "" : request.getParameter("code2");
		List<UsercodeVO> code2List = usercodeSvc.selUnionCode(example);
		modelMap.addAttribute("code2List", code2List);
		if (code2.equals("BBSCAT")) {
			codet = usercodeSvc.selBBSCode(idx);
			codet.setCode2(code2);
		} else {
			codet = usercodeSvc.selBBSCode(idx);
		}
		modelMap.addAttribute("codet", codet);
		return "usercode/detail";
	}

	/* 코드 데이타 삭제 */
	@RequestMapping(value = "/codeDelete", method = { RequestMethod.GET, RequestMethod.POST })
	public String codeDelete(HttpServletRequest request, UsercodeVO codet, ModelMap modelMap,
			RedirectAttributes redirectAttributes) {

		usercodeSvc.delCode(codet.getCode());

		return "redirect:usercodeList";

	}

	@RequestMapping(value = "/selCodeUni", method = { RequestMethod.GET, RequestMethod.POST })
	public String selCodeUni(HttpServletRequest request, UsercodeVO codet, ModelMap modelMap,
			RedirectAttributes redirectAttributes) {

		String val = "사용가능 합니다.";
		if (usercodeSvc.selectByCodeUni(request.getParameter("code")) != null) {
			val = "데이타가 중복됩니다.";
		}

		modelMap.addAttribute("val", val);
		return "common/dummy2";

	}

	@RequestMapping(value = "/codetSave", method = { RequestMethod.GET, RequestMethod.POST })
	public String codetSave(HttpServletRequest request, UsercodeVO codet, ModelMap modelMap,
			RedirectAttributes redirectAttributes) {

		if (codet.getId() != null && codet.getId() > 0) {
			usercodeSvc.updateCodet(codet);

		} else {

			usercodeSvc.insertCodet(codet);

		}
		redirectAttributes.addAttribute("code1", codet.getCode1());
		return "redirect:usercodeList";

	}

	@RequestMapping(value = "/codeExcel")
	public String codeExcel(HttpServletRequest request, SearchVO searchVO, UsercodeExample example, ModelMap modelMap) {

		List<UsercodeVO> listview = usercodeSvc.selectAll2();

		modelMap.addAttribute("listview", listview);

		return "usercode/excel";
	}

}
