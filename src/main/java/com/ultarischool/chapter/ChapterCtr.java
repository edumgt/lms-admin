package com.ultarischool.chapter;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.khsmart.kr.Member1Svc;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

@Controller
public class ChapterCtr {
	@Autowired
	private ChapterSvc chapterSvc;
	@Autowired
	private Member1Svc member1Svc;

	@RequestMapping(value = "/aquaplay")
	public String aquaplay(HttpServletRequest request, ChapterExample example, ModelMap modelMap, HttpSession session) {

		String mp4url = "0";
		if (request.getParameter("mp4url") != null) {
			mp4url = request.getParameter("mp4url");

		}

		String type = "1";
		if (request.getParameter("type") != null) {
			type = request.getParameter("type");

		}

		String leccode = "";
		if (request.getParameter("leccode") != null) {
			leccode = request.getParameter("leccode");

		}
		String movcode = "";
		if (request.getParameter("movcode") != null) {
			movcode = request.getParameter("movcode");

		}

		String rtn = "";

		if (type.equals("1")) {
			rtn = "aqua/player_win";
		} else {
			rtn = "aqua/player_html5";
		}

		modelMap.addAttribute("mp4url", mp4url);
		modelMap.addAttribute("leccode", leccode);
		modelMap.addAttribute("movcode", movcode);
		modelMap.addAttribute("userid", session.getAttribute("USERID"));

		return rtn;
	}

	/* 강의 리스트 */
	@RequestMapping(value = "/chapterList")
	public String chapterList(HttpServletRequest request, ChapterExample example, ModelMap modelMap,
			HttpSession session, SearchVO searchVO) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		example.setCode2(code2);

		example.pageCalculate(chapterSvc.countAllChapter(example));
		List<ChapterVO> chapterList = chapterSvc.selectAllChapter(example);

		modelMap.addAttribute("chapterList", chapterList);

		List<ChapterVO> courseList = chapterSvc.selListCourseHong2();

		modelMap.addAttribute("courseList", courseList);

		modelMap.addAttribute("searchVO", example);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("chapter/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "chapter/list";

		} else {

			return "common/Permi";
		}

	}

	@RequestMapping(value = "/chapterExcel")
	public String chapterExcel(HttpServletRequest request, ChapterExample example, ModelMap modelMap) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		example.setCosn(code2);

		example.pageCalculate(chapterSvc.countAllChapter(example));
		List<ChapterVO> chapterList = chapterSvc.selectAllChapter(example);

		modelMap.addAttribute("chapterList", chapterList);

		List<ChapterVO> courseList = chapterSvc.selListCourse();

		modelMap.addAttribute("courseList", courseList);

		modelMap.addAttribute("searchVO", example);

		return "chapter/excel";
	}

	@RequestMapping(value = "/chapterForm")
	public String chapterForm(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo) {

		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}

		cvo.setLeccode(code2);
		cvo.setIdx("0");

		modelMap.addAttribute("cvo", cvo);

		return "chapter/cform";
	}

	/* 동영상 정보 등록 */
	@RequestMapping(value = "/chapterSave")
	public String chapterSave(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo,
			RedirectAttributes redirect) {

		FileUtil fs = new FileUtil();

		if (!cvo.getImgfile().isEmpty() && (cvo.getImgfile().getSize() > 10)) {

			cvo.setUpfile_name(fs.saveImgFileCourse(request, cvo.getImgfile(), cvo.getUpfile_name()));
		}

		chapterSvc.insertChapter(cvo);

		return "redirect:chapterList";

	}

	@RequestMapping(value = "/chapterUp")
	public String chapterUp(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo,
			RedirectAttributes redirect) {

		FileUtil fs = new FileUtil();

		if (!cvo.getImgfile().isEmpty() && (cvo.getImgfile().getSize() > 10)) {

			cvo.setUpfile_name(fs.saveImgFileCourse(request, cvo.getImgfile(), cvo.getUpfile_name()));
		}

		chapterSvc.updateChapter(cvo);

		return "redirect:chapterList";

	}

	@RequestMapping(value = "/chapterSave2")
	public String chapterSave2(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo,
			RedirectAttributes redirect) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		FileUtil fs = new FileUtil();

		ChapterVO cvotemp;
		cvotemp = chapterSvc.selectChapterOneOrd(cvo);

		if (cvotemp == null) {

			if (!cvo.getChpimg1file().isEmpty() && (cvo.getChpimg1file().getSize() > 10)) {
				cvo.setChpimg1(fs.saveImgFile(request, cvo.getChpimg1file(), cvo.getChpimg1()));
			}

			if (!cvo.getChpimg2file().isEmpty() && (cvo.getChpimg2file().getSize() > 10)) {
				cvo.setChpimg2(fs.saveImgFile(request, cvo.getChpimg2file(), cvo.getChpimg2()));
			}

			if ("0".equals(sn)) {
				chapterSvc.insertChapter(cvo);
			} else {
				chapterSvc.updateChapter(cvo);
			}

			redirect.addAttribute("code2", cvo.getCoid());

			return "redirect:chapterList";

		} else {

			redirect.addAttribute("code2", cvo.getCoid());
			redirect.addAttribute("warning", "ORD");
			return "redirect:chapterForm";
		}

	}

	@RequestMapping(value = "/chapterDelete")
	public String chapterDelete(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo,
			RedirectAttributes redirect) {

		@SuppressWarnings("unused")
		String idx = "0";
		if (request.getParameter("idx") != null) {
			idx = request.getParameter("idx");
		}

		chapterSvc.deleteChapter(cvo);

		return "redirect:chapterList";

	}

	/* 동영상 상세 */
	@RequestMapping(value = "/chapterRead")
	public String chapterRead(HttpServletRequest request, ChapterExample example, ModelMap modelMap, ChapterVO cvo) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		@SuppressWarnings("unused")
		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");
		}

		cvo = chapterSvc.selectChapterOne(Integer.parseInt(sn));
		cvo.setSn(Integer.parseInt(sn));

		modelMap.addAttribute("cvo", cvo);

		return "chapter/cform";
	}
}
