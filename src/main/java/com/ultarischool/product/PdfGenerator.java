package com.ultarischool.product;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.xhtmlrenderer.pdf.ITextFontResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;
//import com.itextpdf.text.pdf.BaseFont;

/*
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.BaseFont;
*/
public class PdfGenerator {

	// private BaseFont bfKorean = null;
	// pivate Font FontKorean = null;

	public void generate(String htmlStr, OutputStream out, String ttfpath) throws Exception {

		/*
		 * Rectangle pageSize = new Rectangle(1440, 720);
		 * pageSize.setBackgroundColor(new BaseColor(0xFF, 0xFF, 0xDE));
		 * 
		 * Document doc = new Document(pageSize); //bfKorean =
		 * BaseFont.createFont("c:\\windows\\fonts\\nanum.ttf", "Identity-H",
		 * BaseFont.NOT_EMBEDDED); bfKorean =
		 * BaseFont.createFont("C:\\tom99\\webapps\\admin\\lg.ttf", "Identity-H",
		 * BaseFont.NOT_EMBEDDED); FontKorean = new Font(bfKorean, 10, Font.NORMAL);
		 * PdfWriter.getInstance(doc, out); doc.open(); doc.add(new
		 * Paragraph("Hello World!", FontKorean)); doc.close();
		 */

		String str1 = "<!DOCTYPE html>" + "<html>" + "<head>" + "<title>EDUMGT</title>"
				+ "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\" />"
				+ "</head><body style=\"font-family:'NanumGothic';\" >"
				+ "<h3 style=\"margin-left:5px;margin-top:40px;margin-bottom:30px;font-family:'NanumGothic';\" >"
				+ "PDF 시험지</h3>"
				+ "<div style=\"margin-left:30px;margin-top:30px;color:#626262;font-size:15px;\" >"
				+ htmlStr
				+ "</div></body></html>";

		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

		byte utf8Bytes[] = str1.getBytes("utf-8");
		org.w3c.dom.Document doc1 = builder.parse(new ByteArrayInputStream(utf8Bytes));
		
		ITextRenderer renderer = new ITextRenderer();

		// ITextFontResolver fontResolver = renderer.getFontResolver();
		// fontResolver.addFont(ttfpath + "/NanumGothic.ttf", BaseFont.IDENTITY_H, true);

		renderer.setDocument(doc1, null);
		renderer.layout();
		renderer.createPDF(out);
		out.close();

		/*
		 * String str = "기분 좋은 날씨인데, 집에만 틀어박혀있어야 한다니.. 뷁";
		 * 
		 * byte defaultBytes[] = str.getBytes(); byte eucBytes[] =
		 * str.getBytes("euc-kr"); byte ksc5601Bytes[] = str.getBytes("ksc5601"); byte
		 * ms949Bytes[] = str.getBytes("ms949"); byte unicodeBytes[] =
		 * str.getBytes("unicode"); //byte utf8Bytes[] = str.getBytes("utf-8"); byte
		 * utf16Bytes[] = str.getBytes("utf-16");
		 * 
		 * System.out.println("Unicode 인코딩 : " + new String(unicodeBytes, "unicode"));
		 * System.out.println("기본 인코딩 : " + new String(defaultBytes));
		 * System.out.println("EUC-KR 인코딩 : " + new String(eucBytes, "euc-kr"));
		 * System.out.println("KSC5601 인코딩 : " + new String(ksc5601Bytes, "ksc5601"));
		 * System.out.println("MS949 인코딩 : " + new String(ms949Bytes, "ms949"));
		 * System.out.println("UTF-8 인코딩 : " + new String(utf8Bytes, "utf-8"));
		 * System.out.println("UTF-16 인코딩 : " + new String(utf16Bytes, "utf-16"));
		 * 
		 */
		
		
	}

}