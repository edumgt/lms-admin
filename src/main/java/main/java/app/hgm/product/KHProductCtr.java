package main.java.app.hgm.product;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import main.java.app.hgm.bbs.BbsSvc;
import main.java.app.hgm.bbs.bbsExample;
import main.java.app.hgm.member.MemberSvc;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.WebUtils;

import tools.jackson.databind.JsonNode;

import edumgt.common.util.SearchVO;

@SuppressWarnings("unused")
@Controller
public class KHProductCtr {

	@Autowired
	private ProductSvc productSvc;

	@Autowired
	private MemberSvc memberSvc;

	@Autowired
	private BbsSvc bbsSvc;

	

	@ResponseBody
	@RequestMapping(value = { "/khordertmp" }, method = { org.springframework.web.bind.annotation.RequestMethod.POST })
	public String ordertmp(HttpSession session, HttpServletRequest request, HttpServletResponse response,
			OrderVO orderVO) throws Exception {
		
		String orderid = "1001";
		if ( request.getParameter("orderid") != null ) {
			orderid = request.getParameter("orderid");
			
		}
		
		
		Integer reserve_use = Integer.valueOf(Integer.parseInt(request.getParameter("chkReserve")));
		Integer reserve_price = Integer.valueOf(0);
		String send_id = "";
		if (session.getAttribute("USERID") != null) {
			send_id = (String) session.getAttribute("USERID");
		}
		String send_name = request.getParameter("send_name");
		String send_tphone = request.getParameter("send_tphone");
		String send_tphone2 = request.getParameter("send_tphone2");
		String send_tphone3 = request.getParameter("send_tphone3");
		send_tphone = send_tphone + "-" + send_tphone2 + "-" + send_tphone3;
		String send_hphone = request.getParameter("send_hphone");
		String send_hphone2 = request.getParameter("send_hphone2");
		String send_hphone3 = request.getParameter("send_hphone3");
		send_hphone = send_hphone + "-" + send_hphone2 + "-" + send_hphone3;
		String address = request.getParameter("send_address1") + " " + request.getParameter("send_address2");
		String sendPost = request.getParameter("send_post1");
		
		
		orderVO.setOrderid(orderid);
		orderVO.setReserve_use(reserve_use);
		orderVO.setReserve_price(reserve_price);
		orderVO.setSend_name(send_name);
		orderVO.setSend_tphone(send_tphone);
		orderVO.setRece_tphone(send_tphone);
		orderVO.setSend_hphone(send_hphone);
		orderVO.setRece_hphone(send_hphone);
		orderVO.setRece_post(sendPost);
		orderVO.setRece_address(address);
		orderVO.setSend_id(send_id);

		this.productSvc.insertOrdertmp(orderVO);
		return "success";
	}

	
}
