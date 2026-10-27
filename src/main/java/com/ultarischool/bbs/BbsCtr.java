package com.ultarischool.bbs;

import java.io.File;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.khsmart.kr.Member1Svc;
import com.ultarischool.chapter.ChapterSvc;
import com.ultarischool.chapter.ChapterVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

@Controller
public class BbsCtr {

	@Autowired
	private BbsSvc bbsSvc;
	@Autowired
	ChapterSvc chapterSvc;
	@Autowired
	private Member1Svc member1Svc;

	/* Editor Test 1 */
	@RequestMapping(value = "/sample1")
	public String sample1(bbs bbs, HttpServletRequest request, bbsExample example, ModelMap modelMap) {

		bbs = bbsSvc.selSampleBbsMediumText(60);

		modelMap.addAttribute("bbs", bbs);

		return "bbs/sample1";
	}

	/* Editor Test 2 */
	@RequestMapping(value = "/sample2")
	public String sample2(bbs bbs, HttpServletRequest request, bbsExample example, ModelMap modelMap) {

		// wangeditor 사용, html 태그 필터 web.xml 에서 중지
		bbs = bbsSvc.selSampleBbsMediumText(60);

		modelMap.addAttribute("bbs", bbs);

		return "bbs/sample2";
	}

	@RequestMapping(value = "/sample3")
	public String sample3(bbs bbs, HttpServletRequest request, bbsExample example, ModelMap modelMap) {

		String memo1 = "";
		memo1 = request.getParameter("memo1");
		bbs.setMemo1(memo1);

		bbsSvc.insertBbs(bbs);

		bbs = bbsSvc.selSampleBbsMediumTextMax();

		modelMap.addAttribute("bbs", bbs);

		return "bbs/sample1";
	}

	/* 관리자 전체 게시물 리스트 */
	@RequestMapping(value = "/bbsList", method = { RequestMethod.GET, RequestMethod.POST })
	public String bbsList(bbs bbs, HttpServletRequest request, bbsExample example, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		List<?> code2List = bbsSvc.selBbsType();
		modelMap.addAttribute("code2List", code2List);

		example.pageCalculate(bbsSvc.countByExample(example));
		List<?> listview = bbsSvc.selectByExample(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("bbs/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "bbs/list";

		} else {

			return "common/Permi";
		}

	}

	/* 게시물 상세 */
	@RequestMapping(value = "/bbsRead")
	public String posts1Read(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		String sn = request.getParameter("sn");

		bbs = bbsSvc.selectByPrimaryKey(Integer.parseInt(sn));

		modelMap.addAttribute("bbs", bbs);

		return "bbs/detail";
	}

	/* 게시물 코드 별 입력 */
	@RequestMapping(value = "/bbsForm")
	public String bbsFormCat(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		String code = request.getParameter("code2");
		modelMap.addAttribute("code", code);
		return "bbs/newform";
	}

	/* 게시물 저장, 업데이트 */
	@RequestMapping(value = "/bbsSave")
	public String bbsSave(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		FileUtil fs = new FileUtil();

		if (!bbs.getImg1file().isEmpty() && (bbs.getImg1file().getSize() > 10)) {
			bbs.setUpfile5(fs.saveImgFile(request, bbs.getImg1file(), bbs.getUpfile5()));
		}

		bbsSvc.updateByExampleBbs(bbs);

		return "redirect:bbsList";
	}

	/* 게시물 저장, 업데이트 */
	@RequestMapping(value = "/bbsSave2")
	public String bbsSave2(HttpSession session, HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		bbs.setMemid((String) session.getAttribute("USERID"));

		FileUtil fs = new FileUtil();

		if (!bbs.getImg1file().isEmpty() && (bbs.getImg1file().getSize() > 10)) {
			bbs.setUpfile5(fs.saveImgFile(request, bbs.getImg1file(), bbs.getUpfile5()));
		}

		bbsSvc.insBbsCodeHj2(bbs);

		return "redirect:bbsList";
	}

	@RequestMapping("/FileDown")
	public ModelAndView download(@RequestParam("filecol") String filecol) {

		// Resolve inside the upload root only (the old code joined the raw parameter to a path: "../" escaped it).
		File file;
		try {
			file = edumgt.common.util.UploadPaths.resolveAdminFile(filecol);
		} catch (java.io.IOException e) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
		}
		if (!file.isFile()) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
		}

		return new ModelAndView("download", "downloadFile", file);
	}

	@RequestMapping(value = "/bbcsList", method = { RequestMethod.GET, RequestMethod.POST })
	public String bbcsList(HttpServletRequest request, bbsExample example, ModelMap modelMap, HttpSession session,
			SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null && !"0".equals(request.getParameter("code2"))) {
			code2 = request.getParameter("code2");

		}
		example.setCourseid(Long.parseLong(code2));

		List<ChapterVO> courseList2 = chapterSvc.selListCourse();

		modelMap.addAttribute("courseList2", courseList2);

		example.pageCalculate(bbsSvc.countByExample2(example));

		List<?> listview = bbsSvc.selectByExample2(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("bbs/list2");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "bbs/list2";

		} else {

			return "common/Permi";
		}

	}

	/* 첨삭 과제 관리 */
	@RequestMapping(value = "/worklist", method = { RequestMethod.GET, RequestMethod.POST })
	public String worklist(HttpServletRequest request, bbsExample example, ModelMap modelMap, HttpSession session,
			SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null && !"0".equals(request.getParameter("code2"))) {
			code2 = request.getParameter("code2");

		}
		example.setCourseid(Long.parseLong(code2));
		List<ChapterVO> courseList2 = chapterSvc.selListCourse();

		modelMap.addAttribute("courseList2", courseList2);

		example.pageCalculate(bbsSvc.countByUserWork(example));
		List<?> listview = bbsSvc.selectByUserWork(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("bbs/worklist");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "bbs/worklist";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/updateWorkTT")
	public String updateWorkTT(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		bbsSvc.updateWorkTT(bbs);

		return "common/dummy";
	}

	@RequestMapping(value = "/bbcsRead")
	public String bbcsRead(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		String sn = request.getParameter("sn");
		bbs = bbsSvc.selectByPrimaryKey(Integer.parseInt(sn));

		modelMap.addAttribute("bbs", bbs);

		return "bbs/detail2";
	}

	@RequestMapping(value = "/bbsDelete")
	public String bbsDelete(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		String idx = request.getParameter("idx");
		bbsSvc.deleteByPrimaryKey(Integer.parseInt(idx));

		return "redirect:bbcsList";
	}

	@RequestMapping(value = "/bbsDelete2")
	public String bbsDelete2(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		String idx = request.getParameter("idx");
		bbsSvc.deleteByPrimaryKey(Integer.parseInt(idx));

		return "redirect:bbsList";
	}

	@RequestMapping(value = "/bbcsSave")
	public String bbcsSave(HttpServletRequest request, bbs bbs, ModelMap modelMap) {

		bbs.setAnsyn(request.getParameter("ansyn"));

		bbsSvc.updateByExampleBbs(bbs);

		return "redirect:bbcsList";
	}

}
