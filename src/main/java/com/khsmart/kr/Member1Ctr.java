package com.khsmart.kr;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.Member1VO;
import com.ultarischool.chapter.ChapterVO;
import com.ultarischool.usert.UsertVO;

import edumgt.common.util.*;

@Controller
public class Member1Ctr {

	@Autowired
	private Member1Svc member1Svc;

	@RequestMapping(value = "/MemberPermi")
	public String MemberPermi(HttpServletRequest request, SearchVO searchVO, HttpSession session, ModelMap modelMap) {

		String srchusertype = "SA";
		if (request.getParameter("srchusertype") != null) {
			srchusertype = request.getParameter("srchusertype");

		}

		searchVO.setSrchusertype(srchusertype);

		List<?> listview = member1Svc.selectMemberPermiList(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("member1/MemberPermi");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "member1/MemberPermi";

		} else {

			return "common/Permi";
		}
	}

	@RequestMapping(value = "/MemberPermiReg")
	public String MemberPermiReg(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap) {

		String usertype = "SA";
		if (request.getParameter("usertype") != null) {
			usertype = request.getParameter("usertype");

		}

		modelMap.addAttribute("usertype", usertype);

		return "member1/MemberPermiReg";
	}

	@RequestMapping(value = "/MemberPermiSave")
	public String MemberPermiSave(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap) {

		String usertype = "SA";
		if (request.getParameter("usertype") != null) {
			usertype = request.getParameter("usertype");

		}

		String progname = "";
		if (request.getParameter("progname") != null) {
			progname = request.getParameter("progname");

		}

		Member1VO mvo = new Member1VO();
		mvo.setUsertype(usertype);
		mvo.setProgname(progname);
		member1Svc.insertPermi(mvo);

		searchVO.setUsertype(usertype);

		List<?> listview = member1Svc.selectMemberPermiList(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "member1/MemberPermi";
	}

	@RequestMapping(value = "/MemberPermiDel")
	public String MemberPermiDel(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		String srchusertype = "CP";
		if (request.getParameter("srchusertype") != null) {
			srchusertype = request.getParameter("srchusertype");

		}

		searchVO.setSrchusertype(srchusertype);
		searchVO.setSn(sn);

		member1Svc.delMemberPermiDel(searchVO);

		List<?> listview = member1Svc.selectMemberPermiList(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "member1/MemberPermi";
	}

	@RequestMapping(value = "/MemberPermiAdd")
	public String MemberPermiAdd(HttpServletRequest request, SearchVO searchVO, ModelMap modelMap) {

		String sn = "0";
		if (request.getParameter("sn") != null) {
			sn = request.getParameter("sn");

		}

		String srchusertype = "CP";
		if (request.getParameter("srchusertype") != null) {
			srchusertype = request.getParameter("srchusertype");

		}

		searchVO.setSrchusertype(srchusertype);
		searchVO.setSn(sn);

		member1Svc.delMemberPermiAdd(searchVO);

		List<?> listview = member1Svc.selectMemberPermiList(searchVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", searchVO);

		return "member1/MemberPermi";
	}

	@RequestMapping(value = "/ExSaveForm")
	public String ExSaveForm(SearchVO searchVO, HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap,
			HttpSession session, HttpServletResponse response) {

		String alertMsg = "";
		modelMap.addAttribute("alertMsg", alertMsg);
		return "posts/ExUpForm";

	}

	@RequestMapping(value = "/ExSave")
	public String ExSave(SearchVO searchVO, HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap,
			HttpSession session, HttpServletResponse response) {

		String path = "";
		path = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin", "")
				+ "/admin";

		FileUtil fs = new FileUtil();
		posts1Info.setImgfile(fs.saveImgFile2(request, posts1Info.getUpexfile()));

		readXlsx2(path + "/" + posts1Info.getImgfile());

		return "redirect:studentList";

	}
	
	@RequestMapping(value = "/ExSave2")
	public String ExSave2(SearchVO searchVO, HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap,
			HttpSession session, HttpServletResponse response) {

		String path = "";
		path = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin", "")
				+ "/admin";

		FileUtil fs = new FileUtil();
		posts1Info.setImgfile(fs.saveImgFile2(request, posts1Info.getUpexfile()));

		readXlsx3(path + "/" + posts1Info.getImgfile());

		return "redirect:khqslist";

	}

	@RequestMapping(value = "/userworkSave")
	public String userworkSave(HttpServletRequest request, Posts1VO posts1Info, ModelMap modelMap, HttpSession session,
			HttpServletResponse response) {

		@SuppressWarnings("unused")
		String path = "";
		path = request.getSession().getServletContext().getContext("/nurse").getRealPath("").replace("nurse", "")
				+ "/admin";

		FileUtil fs = new FileUtil();
		posts1Info.setImgfile(fs.saveImgFile2(request, posts1Info.getUpexfile()));

		member1Svc.insertWorkUser(posts1Info);

		String val = "업로드 하였습니다.";
		modelMap.addAttribute("val", val);
		return "common/dummy2";

	}

	@SuppressWarnings("unused")
	public void readXlsx(String file1) {

		ChapterVO cvo = new ChapterVO();

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file1);
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		XSSFWorkbook workbook = null;
		try {
			workbook = new XSSFWorkbook(fis);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		int rowindex = 0;
		int columnindex = 0;

		String value = "";

		XSSFSheet sheet = workbook.getSheetAt(0);
		XSSFCell cell;

		int rows = sheet.getPhysicalNumberOfRows();

		@SuppressWarnings("unused")
		String rtnVal = "0";

		for (rowindex = 0; rowindex < rows; rowindex++) {

			XSSFRow row = sheet.getRow(rowindex);

			int cells = row.getPhysicalNumberOfCells();

			if (cells > 0) {

				for (columnindex = 0; columnindex < cells; columnindex++) {

					cell = row.getCell(columnindex);

					if (cell != null) {

						value = getStringValue(cell);

						if (value != null && !value.equals("")) {

							if (columnindex == 0) {

								cvo.setCoid(value);
							}

							if (columnindex == 1) {
								cvo.setOrd(Integer.parseInt(value));
							}

							if (columnindex == 2) {
								cvo.setTitle(value);
							}

							if (columnindex == 3) {
								cvo.setRuntime(Integer.parseInt(value));
							}

							if (columnindex == 4) {
								cvo.setChpimg1(value);
							}

							if (columnindex == 5) {

								
								cvo.setPrv(value);
							}

							if (columnindex == 6) {
								cvo.setMp4url(value);
							}

						}

						value = "";

					}

				}

				member1Svc.insertChapter(cvo);
			}

		}

		try {
			workbook.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	
	public void readXlsx2(String file1) {

		UsertVO uvo = new UsertVO();

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file1);
		} catch (FileNotFoundException e) {
			
			//e.printStackTrace();
		}
		XSSFWorkbook workbook = null;
		try {
			workbook = new XSSFWorkbook(fis);
		} catch (IOException e) {
			
			//e.printStackTrace();
		}

		int rowindex = 0;
		int columnindex = 0;

		String value = "";

		XSSFSheet sheet = workbook.getSheetAt(0);
		XSSFCell cell;

		int rows = sheet.getPhysicalNumberOfRows();

		@SuppressWarnings("unused")
		String rtnVal = "0";

		for (rowindex = 0; rowindex < rows; rowindex++) {

			XSSFRow row = sheet.getRow(rowindex);

			int cells = row.getPhysicalNumberOfCells();

			if (cells > 0) {

				for (columnindex = 0; columnindex < cells; columnindex++) {

					cell = row.getCell(columnindex);

					if (cell != null) {

						value = getStringValue(cell);

						if (value != null && !value.equals("")) {

							// 아이디/비번/이름/본인휴대폰/이메일/출생년도/보호자휴대폰/학교/학년/반
							if (columnindex == 0) {
								uvo.setId(value);
							}

							if (columnindex == 1) {
								uvo.setPasswd(value);
							}

							if (columnindex == 2) {
								uvo.setName(value);
							}

							if (columnindex == 3) {
								uvo.setHphone(value);
							}

							if (columnindex == 4) {
								uvo.setEmail(value);
							}

							if (columnindex == 5) {
								uvo.setBirthday(value);
							}

							if (columnindex == 6) {
								uvo.setJob(value);
							}

							if (columnindex == 7) {
								uvo.setAddinfo3(value);
							}

							if (columnindex == 8) {
								uvo.setAddinfo4(value);
							}

							if (columnindex == 9) {
								uvo.setAddinfo5(value);
							}

						}

						value = "";

					}

				}

				try {
					member1Svc.insMemberExcel(uvo);
				} catch (Exception e1) {
					
					//e1.printStackTrace();
				}
			}

		}

		try {
			workbook.close();
		} catch (IOException e) {
			
			//e.printStackTrace();
		}

	}
	
	public void readXlsx3(String file1) {

		UsertVO uvo = new UsertVO();

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file1);
		} catch (FileNotFoundException e) {
			
			//e.printStackTrace();
		}
		XSSFWorkbook workbook = null;
		try {
			workbook = new XSSFWorkbook(fis);
		} catch (IOException e) {
			
			//e.printStackTrace();
		}

		int rowindex = 0;
		int columnindex = 0;

		String value = "";

		XSSFSheet sheet = workbook.getSheetAt(0);
		XSSFCell cell;

		int rows = sheet.getPhysicalNumberOfRows();

		@SuppressWarnings("unused")
		String rtnVal = "0";

		for (rowindex = 0; rowindex < rows; rowindex++) {

			XSSFRow row = sheet.getRow(rowindex);

			int cells = row.getPhysicalNumberOfCells();

			if (cells > 0) {

				for (columnindex = 0; columnindex < cells; columnindex++) {

					cell = row.getCell(columnindex);

					if (cell != null) {

						value = getStringValue(cell);

						if (value != null && !value.equals("")) {

							
							if (columnindex == 0) {
								uvo.setTitle(value);
								
								
							}

							if (columnindex == 1) {
								uvo.setQstsubject(value);
							}

							if (columnindex == 2) {
								uvo.setQmemo(value);
							}

							if (columnindex == 3) {
								uvo.setJungdap(value);
							}

							if (columnindex == 4) {
								uvo.setAns1(value);
							}

							if (columnindex == 5) {
								uvo.setAns2(value);
							}

							if (columnindex == 6) {
								uvo.setAns3(value);
							}

							if (columnindex == 7) {
								uvo.setAns4(value);
							}

							if (columnindex == 8) {
								uvo.setAns5(value);
							}

							

						}

						value = "";

					}

				}

				try {
					member1Svc.insQ1Excel(uvo);
				} catch (Exception e1) {
					
					//e1.printStackTrace();
				}
			}

		}

		try {
			workbook.close();
		} catch (IOException e) {
			
			//e.printStackTrace();
		}

	}

	public static String getStringValue(Cell cell) {
		String rtnValue = "";
		try {
			rtnValue = cell.getStringCellValue();
		} catch (IllegalStateException e) {
			rtnValue = Integer.toString((int) cell.getNumericCellValue());
		}

		return rtnValue;
	}

}
