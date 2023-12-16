package edumgt.common.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ultarischool.product.PdfGenerator;

import javax.net.ssl.HttpsURLConnection;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;

@SuppressWarnings("unused")
@Controller
public class FileUtil {

	public String filePath = "";

	public void saveImgFileTest(HttpServletRequest request, MultipartFile upfiles, String oldfilename) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin";

		System.out.println("*****************************************************");
		System.out.println(filePath);
		System.out.println("*****************************************************");

	}

	public void savePdfFileTest(HttpServletRequest request, String htmlStr) {

		
		 
		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin";

		PdfGenerator pg = new PdfGenerator();
		OutputStream ops;

		try {
			ops = new FileOutputStream(filePath + "/" + "test001.pdf");
			pg.generate(htmlStr, ops, filePath);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public String saveImgFile(HttpServletRequest request, MultipartFile upfiles, String oldfilename) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin";

		System.out.println("*****************************************************");
		System.out.println(filePath);
		System.out.println("*****************************************************");

		String newName = "";

		if (!upfiles.isEmpty()) {
			newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
			saveFile2(upfiles, filePath + "/", newName);
		} else {
			newName = oldfilename;
		}

		return newName;
	}

	public String saveImgFileCourse(HttpServletRequest request, MultipartFile upfiles, String oldfilename) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin/data/lecimg";

		System.out.println("*****************************************************");
		System.out.println(filePath);
		System.out.println("*****************************************************");

		String newName = "";

		if (!upfiles.isEmpty()) {
			newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
			saveFile2(upfiles, filePath + "/", newName);
		} else {
			newName = oldfilename;
		}

		return newName;
	}

	public String saveImgFileQstn(HttpServletRequest request, MultipartFile upfiles, String oldfilename) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin/data/testimg";

		

		String newName = "";

		if (!upfiles.isEmpty()) {
			newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
			saveFile2(upfiles, filePath + "/", newName);
		} else {
			newName = oldfilename;
		}

		return newName;
	}

	public String saveImgFilePd(HttpServletRequest request, MultipartFile upfiles, String oldfilename) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin/data/prdimg";

		System.out.println("*****************************************************");
		System.out.println(filePath);
		System.out.println("*****************************************************");

		String newName = "";

		if (!upfiles.isEmpty()) {
			newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
			saveFile2(upfiles, filePath + "/", newName);
		} else {
			newName = oldfilename;
		}

		return newName;
	}

	public String saveImgFile2(HttpServletRequest request, MultipartFile upfiles) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin";

		String newName = "";

		newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
		saveFile2(upfiles, filePath + "/", newName);

		return newName;
	}

	public String saveHwpFile(HttpServletRequest request, MultipartFile upfiles) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin/hwp";

		String newName = "";

		newName = getNewName() + getFileExtension(upfiles.getOriginalFilename());
		saveFile2(upfiles, filePath + "/", newName);

		return newName;
	}

	public List<FileVO> saveAllFilesBB(HttpServletRequest request, List<MultipartFile> upfiles) {

		filePath = request.getSession().getServletContext().getContext("/khadmin").getRealPath("").replace("khadmin",
				"") + "admin";

		List<FileVO> filelist = new ArrayList<FileVO>();

		for (MultipartFile uploadfile : upfiles) {
			if (uploadfile.getSize() == 0) {
				continue;
			}

			String newName = uploadfile.getOriginalFilename();
			saveFile2(uploadfile, filePath + "/", newName);

			FileVO filedo = new FileVO();
			filedo.setFilename(uploadfile.getOriginalFilename());
			filedo.setRealname(uploadfile.getOriginalFilename());
			filedo.setFilesize(uploadfile.getSize());
			filelist.add(filedo);
		}
		return filelist;
	}

	@RequestMapping(value = "/fileSave")
	public List<FileVO> saveAllFilesBB(List<MultipartFile> upfiles, HttpServletRequest request,
			HttpServletResponse response, String filepath) {

		String filePath = filepath;

		List<FileVO> filelist = new ArrayList<FileVO>();

		for (MultipartFile uploadfile : upfiles) {
			if (uploadfile.getSize() == 0) {
				continue;
			}

			String newName = uploadfile.getOriginalFilename();
			saveFile2(uploadfile, filePath + "/", newName);

			FileVO filedo = new FileVO();
			filedo.setFilename(uploadfile.getOriginalFilename());
			filedo.setRealname(uploadfile.getOriginalFilename());
			filedo.setFilesize(uploadfile.getSize());
			filelist.add(filedo);
		}
		return filelist;
	}

	public String saveFile2(MultipartFile file, String basePath, String fileName) {
		if (file == null || file.getName().equals("") || file.getSize() < 1) {
			return null;
		}

		makeBasePath(basePath);
		String serverFullPath = basePath + fileName;

		File file1 = new File(serverFullPath);
		try {
			file.transferTo(file1);
		} catch (IllegalStateException ex) {
			System.out.println("IllegalStateException: " + ex.toString());
		} catch (IOException ex) {
			System.out.println("IOException: " + ex.toString());
		}

		return serverFullPath;
	}

	public void makeBasePath(String path) {
		File dir = new File(path);
		if (!dir.exists()) {
			dir.mkdirs();
		}
	}

	public String saveFile(MultipartFile file, String basePath, String fileName) {
		if (file == null || file.getName().equals("") || file.getSize() < 1) {
			return null;
		}

		makeBasePath(basePath);
		String serverFullPath = basePath + fileName;

		File file1 = new File(serverFullPath);
		try {
			file.transferTo(file1);
		} catch (IllegalStateException ex) {
			System.out.println("IllegalStateException: " + ex.toString());
		} catch (IOException ex) {
			System.out.println("IOException: " + ex.toString());
		}

		return serverFullPath;
	}

	public String getNewName() {
		SimpleDateFormat ft = new SimpleDateFormat("yyyyMMddhhmmssSSS");
		return ft.format(new Date()) + (int) (Math.random() * 10);
	}

	public String getFileExtension(String filename) {
		Integer mid = filename.lastIndexOf(".");
		return filename.substring(mid, filename.length());
	}

	public String getRealPath(String path, String filename) {
		return path + filename.substring(0, 4) + "/";
	}

	public List<FileVO> saveAllFiles(List<MultipartFile> uploadfile) {
		// TODO Auto-generated method stub
		return null;
	}

	private void sendPost(String targetUrl, String parameters) throws Exception {
		URL url = new URL(targetUrl);
		HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
		con.setRequestProperty("Authorization", "Basic ZW1mcGx1czplbWZvcGx1cw==");
		con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
		con.setRequestMethod("POST");
		con.setDoOutput(true);
		DataOutputStream wr = new DataOutputStream(con.getOutputStream());
		wr.write(parameters.getBytes("UTF-8"));
		wr.flush();
		wr.close();
		int responseCode = con.getResponseCode();
		BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();
		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();
	}

	public void ajax_send() throws Exception {
		String url = "https://kko.emfo-api.co.kr:8080/rest/kakao/send";
		String data = "messages=[{\"phone\":\"01098183974\",\"sender_key\":\"52826b66301009cf41c8a8da5ca901f3f1316394\",\"tmpl_cd\":\"K524_0002\",\"send_msg\":\"테스트입니다.\"}]";
		sendPost(url, data);
	}

	public void ajax_send2() throws Exception {
		String url = "https://kko.emfo-api.co.kr:8080/rest/kakao/send";
		String data = "messages=[{\"phone\":\"01023875836\",\"sender_key\":\"52826b66301009cf41c8a8da5ca901f3f1316394\",\"tmpl_cd\":\"K524_0002\",\"send_msg\":\"테스트입니다.\"}]";
		sendPost(url, data);
	}

}
