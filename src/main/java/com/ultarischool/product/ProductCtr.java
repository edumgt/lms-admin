package com.ultarischool.product;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.khsmart.kr.Member1Svc;
import com.ultarischool.chapter.ChapterVO;

import edumgt.common.util.FileUtil;
import edumgt.common.util.SearchVO;

import kr.dogfoot.hwplib.object.HWPFile;
import kr.dogfoot.hwplib.reader.HWPReader;
import kr.dogfoot.hwplib.tool.textextractor.TextExtractMethod;
import kr.dogfoot.hwplib.tool.textextractor.TextExtractOption;
import kr.dogfoot.hwplib.tool.textextractor.TextExtractor;

import java.io.File;

@SuppressWarnings("unused")
@Controller
public class ProductCtr {

	@Autowired
	private ProductSvc productSvc;
	@Autowired
	private Member1Svc member1Svc;

	@RequestMapping(value = "/qstnSavePdf")
	public String qstnSavePdf(HttpServletRequest request, productExample example, ModelMap modelMap) {

		FileUtil fs = new FileUtil();
		String str = request.getParameter("hval");
		String rst = "";
		fs.savePdfFileTest(request, str);

		modelMap.addAttribute("result", "/admin/test001.pdf");

		return "common/dummy4";
	}

	@RequestMapping(value = "/hwpdev1")
	public String hwpdev1(HttpServletRequest request, productExample example, ModelMap modelMap) {

		return "product/hwpdev1";
	}

	/* pdf, hwp 파싱 후 */
	@RequestMapping(value = "/hwpdev2")
	public String hwpdev2(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String output = "";
		HWPFile hwpFile;

		try {

			String path = "";
			path = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
					"") + "/admin/hwp";

			FileUtil fs = new FileUtil();
			faqinfo.setImgfile(fs.saveHwpFile(request, faqinfo.getUpexfile()));

			if (faqinfo.getImgfile().indexOf(".hwp") > 1) {
				hwpFile = HWPReader.fromFile(path + "/" + faqinfo.getImgfile());
				TextExtractOption option = new TextExtractOption();
				option.setMethod(TextExtractMethod.InsertControlTextBetweenParagraphText);
				option.setWithControlChar(false);
				option.setAppendEndingLF(true);
				String hwpText = TextExtractor.extract(hwpFile, option);
				
				output = hwpText;
			}

			if (faqinfo.getImgfile().indexOf(".pdf") > 1) {

				File source = new File(path + "/" + faqinfo.getImgfile());
				PDDocument pdfDoc = Loader.loadPDF(source);
				String text = new PDFTextStripper().getText(pdfDoc);
				
				output = text;
			}

		} catch (Exception e) {

			e.printStackTrace();
		}

		modelMap.addAttribute("output", output);

		return "product/hwpdev2";
	}

	@RequestMapping(value = "/ordbookExcel")
	public String ordbookExcel(SearchVO searchVO, product product, ModelMap modelMap) {

		List<?> listview = productSvc.ordbookExcel();

		modelMap.addAttribute("listview", listview);

		return "product/ordbkExcel";
	}

	@RequestMapping(value = "/bkDelete")
	public String productDelete(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String prdcode = request.getParameter("prdcode");

		productSvc.delete(prdcode);

		return "redirect:productList";
	}

	/* 교재 정보 상세 */
	@RequestMapping(value = "/productRead")
	public String productRead(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String prdcode = request.getParameter("prdcode");
		faqinfo = productSvc.selectBook(prdcode);

		modelMap.addAttribute("faqinfo", faqinfo);

		List<product> selctt111 = productSvc.selCTT120();
		modelMap.addAttribute("selctt111", selctt111);

		List<?> catlist = productSvc.selPrCat001();
		modelMap.addAttribute("catlist", catlist);

		return "product/form";
	}

	/* 교재 정보 입력 */
	@RequestMapping(value = "/productForm")
	public String productForm(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		List<product> selctt111 = productSvc.selCTT120();
		modelMap.addAttribute("selctt111", selctt111);

		List<?> catlist = productSvc.selPrCat001();
		modelMap.addAttribute("catlist", catlist);

		return "product/form";
	}

	/* 교재 정보 목록 */
	@RequestMapping(value = "/productList")
	public String proList(HttpServletRequest request, SearchVO searchVO, HttpSession session,productExample example, ModelMap modelMap) {

		example.pageCalculate(productSvc.countByExample(example));

		List<?> listview = productSvc.selBkList(example);

		List<?> catlist = productSvc.selPrCat001();
		modelMap.addAttribute("catlist", catlist);

		modelMap.addAttribute("listview", listview);

		modelMap.addAttribute("searchVO", example);
		
		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("product/list");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "product/list";

		} else {

			return "common/Permi";
		}

		
	}

	/* 교재 구매 목록 */
	@RequestMapping(value = "/basketList")
	public String basketList(productExample example, SearchVO searchVO, HttpSession session,ModelMap modelMap) {

		productSvc.batchUpBasket();

		example.pageCalculate(productSvc.countByExample2(example));
		List<?> listview = productSvc.selBookSellList(example);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("searchVO", example);
		
		searchVO.setUsertype((String) session.getAttribute("USERTYPE"));
		searchVO.setProgname("product/list2");
		if (member1Svc.selectMemberPermiOne(searchVO) != null
				&& !member1Svc.selectMemberPermiOne(searchVO).equals("")) {
			return "product/list2";

		} else {

			return "common/Permi";
		}

		
	}

	@RequestMapping(value = "/excelcpnuserupload")
	public String excelcpnuserupload(productExample example, ModelMap modelMap) {

		return "product/excelcpnuserupload";
	}

	/* 엑셀 회원 업로드 */
	@RequestMapping(value = "/excelbookupload")
	public String excelbookupload(productExample example, ModelMap modelMap) {

		return "product/excelbookupload";
	}
	
	/* 엑셀 문항 업로드 */
	@RequestMapping(value = "/exceltup")
	public String excelbookupload2(productExample example, ModelMap modelMap) {

		return "product/excelbookupload2";
	}

	public void readXlsx(String file1) {

		product cvo = new product();

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file1);
		} catch (FileNotFoundException e) {

			e.printStackTrace();
		}
		XSSFWorkbook workbook = null;
		try {
			workbook = new XSSFWorkbook(fis);
		} catch (IOException e) {

			e.printStackTrace();
		}

		int rowindex = 0;
		int columnindex = 0;

		String value = "";

		XSSFSheet sheet = workbook.getSheetAt(0);
		XSSFCell cell;

		int rows = sheet.getPhysicalNumberOfRows();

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

								cvo.setPrdcode(value);
							}

							if (columnindex == 1) {
								cvo.setSend_id(value);
							}

							if (columnindex == 2) {
								cvo.setOpttitle7(value);
							}

							if (columnindex == 3) {
								cvo.setOptcode7(value);
							}

							if (columnindex == 4) {
								cvo.setToss(value);
							}

						}

						value = "";

					}

				}

				productSvc.upBasketSongJang(cvo);
			}

		}

		try {
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}

	}

	public void readXlsxCpn(String file1) {

		product cvo = new product();

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file1);
		} catch (FileNotFoundException e) {

			e.printStackTrace();
		}
		XSSFWorkbook workbook = null;
		try {
			workbook = new XSSFWorkbook(fis);
		} catch (IOException e) {

			e.printStackTrace();
		}

		int rowindex = 0;
		int columnindex = 0;

		String value = "";

		XSSFSheet sheet = workbook.getSheetAt(0);
		XSSFCell cell;

		int rows = sheet.getPhysicalNumberOfRows();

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
								cvo.setSend_id(value);
							}
							if (columnindex == 1) {

								cvo.setPrdcode(value);
							}

						}

						value = "";

					}

				}

				productSvc.insExCpnUser(cvo);
			}

		}

		try {
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}

	}

	@RequestMapping(value = "/proExSave")
	public String proExSave(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String path = "";
		path = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin", "")
				+ "/admin";

		FileUtil fs = new FileUtil();
		faqinfo.setImgfile(fs.saveImgFile2(request, faqinfo.getUpexfile()));

		readXlsx(path + "/" + faqinfo.getImgfile());

		return "redirect:basketList";
	}

	@RequestMapping(value = "/proExSaveCpn")
	public String proExSaveCpn(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String path = "";
		path = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin", "")
				+ "/admin";

		FileUtil fs = new FileUtil();
		faqinfo.setImgfile(fs.saveImgFile2(request, faqinfo.getUpexfile()));

		readXlsxCpn(path + "/" + faqinfo.getImgfile());

		return "redirect:coupon2List";
	}

	/* 교재 구매 뷰 */
	@RequestMapping(value = "/basketOne")
	public String basketOne(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String sn = request.getParameter("sn");

		faqinfo = productSvc.selBookSellOne(sn);

		modelMap.addAttribute("faqinfo", faqinfo);

		return "product/form2";
	}

	@RequestMapping(value = "/prdsellSave")
	public String prdsellSave(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		productSvc.selBookUp(faqinfo);

		return "redirect:basketList";
	}

	@RequestMapping(value = "/prdsellDel")
	public String prdsellDel(HttpServletRequest request, product faqinfo, ModelMap modelMap) {

		String idx = request.getParameter("idx");
		productSvc.upSellCancel(idx);

		return "redirect:basketList";
	}

	/* 교재 저장 */
	@RequestMapping(value = "/productSave")
	public String productSave(HttpServletRequest request, product cvo, ModelMap modelMap) {

		FileUtil fs = new FileUtil();

		if (!cvo.getCosimg1file().isEmpty() && (cvo.getCosimg1file().getSize() > 10)) {
			cvo.setCosimg1(fs.saveImgFilePd(request, cvo.getCosimg1file(), cvo.getCosimg1()));
		}
		if (!cvo.getCosimg2file().isEmpty() && (cvo.getCosimg2file().getSize() > 10)) {
			cvo.setCosimg2(fs.saveImgFilePd(request, cvo.getCosimg2file(), cvo.getCosimg2()));
		}
		if (!cvo.getCosimg3file().isEmpty() && (cvo.getCosimg3file().getSize() > 10)) {
			cvo.setCosimg3(fs.saveImgFilePd(request, cvo.getCosimg3file(), cvo.getCosimg3()));
		}
		if (!cvo.getCosimg4file().isEmpty() && (cvo.getCosimg4file().getSize() > 10)) {
			cvo.setCosimg4(fs.saveImgFilePd(request, cvo.getCosimg4file(), cvo.getCosimg4()));
		}

		if (!cvo.getCosimg5file().isEmpty() && (cvo.getCosimg5file().getSize() > 10)) {
			cvo.setCosimg5(fs.saveImgFilePd(request, cvo.getCosimg5file(), cvo.getCosimg5()));
		}

		if (cvo.getSn() == null || "".equals(cvo.getSn())) {

			productSvc.insert(cvo);

			String productcode = "";
			productcode = productSvc.selMaxProByIdx();

			product prdr = new product();

			prdr.setPrdcode(productcode);
			prdr.setCatcode(cvo.getCatcode());

		} else {
			productSvc.updateProduct(cvo);
		}

		return "redirect:productList";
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
