package main.java.app.hgm.bbs;

import java.io.File;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import main.java.app.hgm.bbs.BbsCtr;
import main.java.app.hgm.bbs.BbsSvc;
import main.java.app.hgm.bbs.bbs;
import main.java.app.hgm.bbs.bbsExample;
import main.java.app.hgm.chapter.ChapterSvc;
import main.java.app.hgm.chapter.ChapterVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class BbsCtr {
  @Autowired
  private BbsSvc bbsSvc;
  
  @Autowired
  ChapterSvc chapterSvc;
  
  @RequestMapping(value = "/bbsList")
  public String bbsList(bbs bbs1, HttpServletRequest request, bbsExample example, ModelMap modelMap) {
    List<?> code2List = this.bbsSvc.selBbsType();
    modelMap.addAttribute("code2List", code2List);
    String code = request.getParameter("code");
    example.setCode2(code);
    example.pageCalculate(Integer.valueOf(this.bbsSvc.countByExample(example)));
    List<?> listview = this.bbsSvc.selectByExample(example);
    example.setTitle(this.bbsSvc.selectByBbsTitle(example));
    modelMap.addAttribute("listview", listview);
    modelMap.addAttribute("searchVO", example);
    return "contents/List";
  }
  
  @RequestMapping(value = "/notice")
  public String noticeList(bbs bbs1, HttpServletRequest request, bbsExample example, ModelMap modelMap) {
    List<?> code2List = this.bbsSvc.selBbsType();
    modelMap.addAttribute("code2List", code2List);
    String code = "notice";
    example.setCode2(code);
    example.pageCalculate(Integer.valueOf(this.bbsSvc.countByExample(example)));
    List<?> listview = this.bbsSvc.selectByExample(example);
    example.setTitle(this.bbsSvc.selectByBbsTitle(example));
    modelMap.addAttribute("listview", listview);
    modelMap.addAttribute("searchVO", example);
    return "contents/notice";
  }
  
  @RequestMapping({"/bbsRead"})
  public String posts1Read(HttpServletRequest request, bbs bbs1, ModelMap modelMap) {
    String sn = request.getParameter("sn");
    bbs1 = this.bbsSvc.selectByPrimaryKey(Integer.valueOf(Integer.parseInt(sn)));
    modelMap.addAttribute("bbs", bbs1);
    return "contents/detail";
  }
  
  @RequestMapping({"/bbsSave"})
  public String bbsSave(HttpServletRequest request, bbs bbs1, ModelMap modelMap) {
    this.bbsSvc.updateByExampleBbs(bbs1);
    return "redirect:bbsList";
  }
  
  @RequestMapping({"/FileDown"})
  public ModelAndView download(@RequestParam("filecol") String filecol) {
    String path = "C:\\tom99\\webapps\\admin\\";
    String fullPath = path + filecol;
    File file = new File(fullPath);
    return new ModelAndView("download", "downloadFile", file);
  }
  
  @RequestMapping(value = "/bbcsList")
  public String bbcsList(HttpServletRequest request, bbsExample example, ModelMap modelMap) {
    String code2 = "0";
    if (request.getParameter("code2") != null && !"0".equals(request.getParameter("code2")))
      code2 = request.getParameter("code2"); 
    example.setCourseid(Integer.parseInt(code2));
    List<ChapterVO> courseList2 = this.chapterSvc.selListCourse();
    modelMap.addAttribute("courseList2", courseList2);
    example.pageCalculate(Integer.valueOf(this.bbsSvc.countByExample2(example)));
    List<?> listview = this.bbsSvc.selectByExample2(example);
    modelMap.addAttribute("listview", listview);
    modelMap.addAttribute("searchVO", example);
    return "bbs/list2";
  }
  
  @RequestMapping({"/bbcsRead"})
  public String bbcsRead(HttpServletRequest request, bbs bbs1, ModelMap modelMap) {
    String sn = request.getParameter("sn");
    bbs1 = this.bbsSvc.selectByPrimaryKey(Integer.valueOf(Integer.parseInt(sn)));
    modelMap.addAttribute("bbs", bbs1);
    return "bbs/detail2";
  }
  
  @RequestMapping({"/bbsDelete"})
  public String bbsDelete(HttpServletRequest request, bbs bbs1, ModelMap modelMap) {
    String idx = request.getParameter("idx");
    this.bbsSvc.deleteByPrimaryKey(Integer.valueOf(Integer.parseInt(idx)));
    return "redirect:bbsList";
  }
  
  @RequestMapping({"/bbcsSave"})
  public String bbcsSave(HttpServletRequest request, bbs bbs1, ModelMap modelMap) {
    bbs1.setAnsyn(request.getParameter("ansyn"));
    this.bbsSvc.updateByExampleBbs(bbs1);
    return "redirect:bbcsList";
  }
}
