package com.ultarischool.notice;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.Member1Svc;
import com.ultarischool.chapter.ChapterSvc;
import com.ultarischool.chapter.ChapterVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.FileVO;
import edumgt.common.util.SearchVO;

@SuppressWarnings("unused")
@Controller
public class Posts1Ctr {

	@Autowired
	private Posts1Svc posts1Svc;

	@Autowired
	private ChapterSvc chapterSvc;
	@Autowired
	private Member1Svc member1Svc;

	/* 관리자 중 학습후기 목록 */
	@RequestMapping(value = "/StudyPList")
	public String StudyPList(HttpServletRequest request, com.ultarischool.notice.SearchVO searchVO, ModelMap modelMap,
			HttpSession session) {
		String code2 = "0";
		if (request.getParameter("code2") != null) {
			code2 = request.getParameter("code2");

		}
		searchVO.setCode2(code2);
		List<ChapterVO> courseList = chapterSvc.selListCourse();
		modelMap.addAttribute("courseList", courseList);
		searchVO.pageCalculate(posts1Svc.selectStudyPosts1Count(searchVO));
		List<?> listview = posts1Svc.selectStudyPosts1List(searchVO);
		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		edumgt.common.util.SearchVO searchVO2 = new edumgt.common.util.SearchVO();
		searchVO2.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO2.setProgname("posts/StudyPostsList");
		if (member1Svc.selectMemberPermiOne(searchVO2) != null
				&& !member1Svc.selectMemberPermiOne(searchVO2).equals("")) {
			return "posts/StudyPostsList";

		} else {

			return "common/Permi";
		}

	}

	/* 관리자 중 학습후기 메인노출 */
	@RequestMapping(value = "/postUpMain")
	public String postUpMain(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		String type = "";
		if (request.getParameter("type") != null) {
			type = request.getParameter("type");
		}

		if (type.equals("1")) {
			posts1Svc.postUpMain2(sn);
		} else {
			posts1Svc.postUpMain(sn);
		}

		return "common/dummy";

	}

	/* tsche 일정 뷰 */
	@RequestMapping(value = "/vwcal")
	public String VwCalRead(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		calendar mvo = new calendar();

		mvo = posts1Svc.selectCalOne(sn);
		modelMap.addAttribute("mvo", mvo);

		return "posts/vwcal";

	}

	@RequestMapping(value = "/vwcal2")
	public String VwCalRead2(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		calendar mvo = new calendar();

		mvo = posts1Svc.selectCalOne(sn);
		modelMap.addAttribute("mvo", mvo);

		return "posts/vwcal2";

	}

	@RequestMapping(value = "/newcal")
	public String newcal(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String ymd = "";
		if (request.getParameter("ymd") != null) {
			ymd = request.getParameter("ymd");
		}

		String prgcode = "";
		if (request.getParameter("prgcode") != null) {
			prgcode = request.getParameter("prgcode");
		}

		String srchuserid = "";
		if (request.getParameter("srchuserid") != null) {
			srchuserid = request.getParameter("srchuserid");
		}

		calendar mvo = new calendar();

		mvo.setSrchprgcode(prgcode);
		mvo.setSrchuserid(srchuserid);

		mvo.setYmd(ymd);

		mvo.setYyyy(ymd.split("-")[0]);
		mvo.setMm(ymd.split("-")[1]);
		mvo.setDd(ymd.split("-")[2]);

		modelMap.addAttribute("mvo", mvo);

		return "posts/newcal";

	}

	@RequestMapping(value = "/calDel")
	public String calDelete(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		String sn = "";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");
		}

		posts1Svc.deleteCalOne(sn);

		calendar mvo = new calendar();
		mvo.setStatus("삭제");

		modelMap.addAttribute("mvo", mvo);

		return "posts/closepop";

	}

	@RequestMapping(value = "/calSave")
	public String calSave(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session,
			calendar mvo) {

		String userid = request.getParameter("userid");
		String prgcode = request.getParameter("prgcode");

		mvo.setUserid(userid);
		mvo.setPrgcode(prgcode);

		posts1Svc.insertCalOne(mvo);

		mvo.setDdd("END");

		modelMap.addAttribute("mvo", mvo);

		return "posts/closepop";

	}

	@RequestMapping(value = "/calendar")
	public String calendar1(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap, HttpSession session) {

		List<?> listview = posts1Svc.selectCalList();

		modelMap.addAttribute("listview", listview);

		return "posts/calendar";

	}

	@RequestMapping(value = "/PostList")
	public String posts1(HttpServletRequest request, com.ultarischool.notice.SearchVO searchVO, ModelMap modelMap,
			HttpSession session) {

		searchVO.pageCalculate(posts1Svc.selectPosts1Count(searchVO));

		List<?> listview = posts1Svc.selectPosts1List(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "posts/PostsList";

	}

	@RequestMapping(value = "/PostForm")
	public String posts1Form(HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap) {

		return "posts/PostsForm";
	}

	@RequestMapping(value = "/PostRead")
	public String posts1Read(HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap) {

		String sn = request.getParameter("sn");

		posts1Info = posts1Svc.selectPosts1One(sn);

		modelMap.addAttribute("posts1Info", posts1Info);

		return "posts/PostsRead";
	}

	@RequestMapping(value = "/PostSave")
	public String posts1Save(com.ultarischool.notice.SearchVO searchVO, HttpServletRequest request, Posts1VO posts1Info,
			ModelMap modelMap) {

		String USERID = "";
		if (request.getSession().getAttribute("USERID") != null) {
			USERID = (String) request.getSession().getAttribute("USERID");
		}

		FileUtil fs = new FileUtil();

		if (!posts1Info.getImg1file().isEmpty() && (posts1Info.getImg1file().getSize() > 10)) {
			posts1Info.setUpfile5(fs.saveImgFile(request, posts1Info.getImg1file(), posts1Info.getUpfile5()));
		}
		posts1Info.setMemid(USERID);

		posts1Svc.insNotice(posts1Info);

		searchVO.pageCalculate(posts1Svc.selectPosts1Count(searchVO)); // startRow, endRow

		List<?> listview = posts1Svc.selectPosts1List(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "posts/PostsList";
	}

	@RequestMapping(value = "/PostUp")
	public String posts1Up(com.ultarischool.notice.SearchVO searchVO, HttpServletRequest request, Posts1VO posts1Info,
			ModelMap modelMap) {

		String USERID = "";
		if (request.getSession().getAttribute("USERID") != null) {
			USERID = (String) request.getSession().getAttribute("USERID");
		}

		FileUtil fs = new FileUtil();

		if (!posts1Info.getImg1file().isEmpty() && (posts1Info.getImg1file().getSize() > 10)) {
			posts1Info.setUpfile5(fs.saveImgFile(request, posts1Info.getImg1file(), posts1Info.getUpfile5()));
		}

		String idx = request.getParameter("idx");
		String subject = request.getParameter("subject");
		String content = request.getParameter("content");

		posts1Info.setMemid(USERID);
		posts1Info.setSubject(subject);
		posts1Info.setContent(content);
		posts1Info.setIdx(idx);

		posts1Svc.updNotice(posts1Info);

		searchVO.pageCalculate(posts1Svc.selectPosts1Count(searchVO));

		List<?> listview = posts1Svc.selectPosts1List(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "posts/PostsList";
	}

	@RequestMapping(value = "/PostDelete")
	public String posts1Delete(HttpServletRequest request, com.ultarischool.notice.SearchVO searchVO,
			Posts1VO posts1Info, ModelMap modelMap) {

		String idx = request.getParameter("idx");
		posts1Svc.Posts1Delete(idx);

		searchVO.pageCalculate(posts1Svc.selectPosts1Count(searchVO)); // startRow, endRow

		List<?> listview = posts1Svc.selectPosts1List(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "posts/PostsList";
	}

}
