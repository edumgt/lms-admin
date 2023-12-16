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

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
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

import com.fasterxml.jackson.databind.JsonNode;

import edumgt.common.util.SearchVO;

@SuppressWarnings("unused")
@Controller
public class ProductCtr {

	@Autowired
	private ProductSvc productSvc;

	@Autowired
	private MemberSvc memberSvc;

	@Autowired
	private BbsSvc bbsSvc;

	@RequestMapping({ "/goods/detail" })
	public String LectureList(HttpServletRequest request, ProductVO productVO, ModelMap modelMap, HttpSession session,
			bbsExample bExample) {

		String lecoption = "";
		if (request.getParameter("lecoption") != null) {
			lecoption = request.getParameter("lecoption");
		}

		String leccode = request.getParameter("leccode");
		productVO = this.productSvc.selectlecDetail(leccode);
		modelMap.addAttribute("pvo", productVO);

		List chapterVOList = this.productSvc.selChapterList(leccode);
		modelMap.addAttribute("clist", chapterVOList);
		bExample.setCode2("review");
		bExample.setLeccode(leccode);

		bExample.pageCalculate(Integer.valueOf(this.bbsSvc.countByReview(bExample)));

		List rvList = this.bbsSvc.selectByReview(bExample);
		modelMap.addAttribute("rvlist", rvList);

		modelMap.addAttribute("lecoption", lecoption);

		return "goods/lectureDetail";
	}

	@RequestMapping({ "/goods/detailp" })
	public String prdDetail(HttpServletRequest request, ProductVO productVO, ModelMap modelMap, HttpSession session,
			bbsExample bExample) {
		String prdcode = request.getParameter("leccode");

		productVO = this.productSvc.selectprdDetail(prdcode);
		modelMap.addAttribute("pvo", productVO);
		List chapterVOList = this.productSvc.selChapterList(prdcode);
		modelMap.addAttribute("clist", chapterVOList);
		bExample.setCode2("review");
		bExample.setLeccode(prdcode);

		bExample.pageCalculate(Integer.valueOf(this.bbsSvc.countByReview(bExample)));
		List rvList = this.bbsSvc.selectByReview(bExample);
		modelMap.addAttribute("rvlist", rvList);
		return "goods/prdDetail";
	}

	

	@RequestMapping({ "/order/cart" })
	public String basketList(ProductVO cartVO, ModelMap modelMap, HttpServletRequest request,
			HttpServletResponse response) {

		Cookie cookie = WebUtils.getCookie(request, "cartCookie");
		if (cookie == null) {
			String ckid = RandomStringUtils.random(6, true, true);
			Cookie cartCookie = new Cookie("cartCookie", ckid);
			cartCookie.setPath("/");
			cartCookie.setMaxAge(86400);
			response.addCookie(cartCookie);
		}
		String ckValue = cookie.getValue();

		cartVO.setUniq_id(ckValue);
		List listview = this.productSvc.selCartList(cartVO);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("cartVO", cartVO);
		return "goods/cart";
	}

	@ResponseBody
	@RequestMapping({ "/delBasket" })
	public String basketDel(HttpServletRequest request, ProductVO faqinfo, ModelMap modelMap, ProductVO cartVO) {
		String uniq_id = request.getParameter("uniq_id");
		String prdcode = request.getParameter("prdcode");
		cartVO.setUniq_id(uniq_id);
		cartVO.setPrdcode(prdcode);
		this.productSvc.cartDelete(cartVO);
		return "1";
	}

	@ResponseBody
	@RequestMapping({ "/qaBasket" })
	public String basketQa(HttpServletRequest request, ModelMap modelMap, ProductVO cartVO) {
		String uniq_id = request.getParameter("uniq_id");
		String prdcode = request.getParameter("prdcode");
		String num = request.getParameter("qa");
		cartVO.setUniq_id(uniq_id);
		cartVO.setPrdcode(prdcode);
		cartVO.setAmount(num);
		this.productSvc.cartQa(cartVO);
		return "1";
	}

	@ResponseBody
	@RequestMapping(value = { "/cart" }, method = { org.springframework.web.bind.annotation.RequestMethod.POST })
	public int cart(HttpSession session, HttpServletRequest request, HttpServletResponse response, ProductVO cartVO)
			throws Exception {
		Cookie cookie = WebUtils.getCookie(request, "cartCookie");
		String prdtype = request.getParameter("prdtype");
		String prdcode = request.getParameter("prdCode");
		String leccode = request.getParameter("lecCode");
		String lecoption = request.getParameter("lecoption");

		String userid = (String) session.getAttribute("USERID");
		cartVO.setOpttitle7(userid);

		System.out.println("lecoption=" + lecoption);

		Integer chkCart = Integer.valueOf(1);

		System.out.println("cookie=" + cookie);

		if (cookie == null) {
			String ckid = RandomStringUtils.random(6, true, true);
			Cookie cartCookie = new Cookie("cartCookie", ckid);
			cartCookie.setPath("/");
			cartCookie.setMaxAge(86400);
			response.addCookie(cartCookie);
			cartVO.setUniq_id(ckid);

			if (("1".equals(lecoption)) || ("3".equals(lecoption))) {
				cartVO.setPrdtype("L");
				cartVO.setPrdcode(leccode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}
			}

			if ("4".equals(lecoption)) {
				cartVO.setPrdtype("T");
				cartVO.setPrdcode(prdcode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}
			}

			if (("2".equals(lecoption)) || ("3".equals(lecoption))) {
				cartVO.setPrdtype("P");
				cartVO.setPrdcode(prdcode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}
			}

		} else if (cookie != null) {
			String ckValue = cookie.getValue();
			cartVO.setUniq_id(ckValue);

			if (("1".equals(lecoption)) || ("3".equals(lecoption))) {
				cartVO.setPrdtype("L");
				cartVO.setPrdcode(leccode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}
			}

			if (("2".equals(lecoption)) || ("3".equals(lecoption))) {
				cartVO.setPrdtype("P");
				cartVO.setPrdcode(prdcode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}
			}

			if ("4".equals(lecoption)) {
				cartVO.setPrdtype("T");
				cartVO.setPrdcode(prdcode);
				if (this.productSvc.cartCheck(cartVO) != 0)
					chkCart = Integer.valueOf(2);
				else {
					this.productSvc.cartInsert(cartVO);
				}

			}

			cookie.setPath("/");
			cookie.setMaxAge(86400);
			response.addCookie(cookie);
		}

		return chkCart.intValue();
	}

	@ResponseBody
	@RequestMapping(value = { "/order" }, method = { org.springframework.web.bind.annotation.RequestMethod.POST })
	public String order(HttpSession session, HttpServletRequest request, HttpServletResponse response, ProductVO cartVO)
			throws Exception {
		String uniq_id = request.getParameter("uniq_id");
		cartVO.setUniq_id(uniq_id);
		DateFormat dateFormat = new SimpleDateFormat("yyyyMMDDHHmm");
		Date date = new Date();
		String strDt = dateFormat.format(date);
		String oid = strDt + uniq_id;
		cartVO.setOrderid(oid);
		this.productSvc.orderInsert(cartVO);

		return oid;
	}

	@ResponseBody
	@RequestMapping(value = { "/ordertmp" }, method = { org.springframework.web.bind.annotation.RequestMethod.POST })
	public String ordertmp(HttpSession session, HttpServletRequest request, HttpServletResponse response,
			OrderVO orderVO) throws Exception {

		String orderid = request.getParameter("orderid");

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

	@RequestMapping({ "/order/settle" })
	public String settle(ProductVO cartVO, ModelMap modelMap, HttpServletRequest request, HttpSession session) {
		String userid = "";
		String domain = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
		String order_id = request.getParameter("order_id");
		if (session.getAttribute("USERID") != null) {
			userid = (String) session.getAttribute("USERID");
		}
		String uniq_id = request.getParameter("uniq_id");
		cartVO.setOrderid(order_id);
		cartVO.setUniq_id(uniq_id);

		List listview = this.productSvc.selOrderList(cartVO);

		Integer reserve = this.memberSvc.selMemReserve(userid);
		modelMap.addAttribute("reserve", reserve);

		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("cartVO", cartVO);
		modelMap.addAttribute("domain", domain);
		return "goods/settle";
	}

	@RequestMapping({ "/lecture/detail" })
	public String productRead(HttpServletRequest request, ProductVO faqinfo, ModelMap modelMap) {
		String sn = request.getParameter("leccode");
		faqinfo = this.productSvc.selectlecDetail(sn);
		modelMap.addAttribute("faqinfo", faqinfo);
		return "goods/lecturedetail";
	}

	@RequestMapping({ "/basketOne" })
	public String basketOne(HttpServletRequest request, ProductVO faqinfo, ModelMap modelMap) {
		String sn = request.getParameter("sn");
		faqinfo = this.productSvc.selBookSellOne(sn);
		modelMap.addAttribute("faqinfo", faqinfo);
		return "product/form2";
	}

	@RequestMapping({ "/success" })
	public String paySuccess(

			OrderVO orderVO, ProductVO cartVO, HttpServletRequest request, ModelMap modelMap, HttpSession session) {

		String userid = "";
		if (session.getAttribute("USERID") != null) {
			userid = (String) session.getAttribute("USERID");
		}
		String orderid = request.getParameter("orderId");
		Integer settlePrice = Integer.valueOf(Integer.parseInt(request.getParameter("amount")));

		String send_name = request.getParameter("customerName");
		cartVO.setOrderid(orderid);
		orderVO.setOrderid(orderid);
		orderVO.setSend_id(userid);
		orderVO.setSend_name(send_name);
		orderVO.setPay_method("PC");
		orderVO.setPrd_price(settlePrice);
		orderVO.setTotal_price(settlePrice);

		productSvc.payInserthj1(orderVO);

		List listview = this.productSvc.selOrderList(cartVO);
		modelMap.addAttribute("listview", listview);
		modelMap.addAttribute("orderVO", orderVO);
		return "order/success";
	}

	@RequestMapping({ "/fail" })
	public String failPayment(@RequestParam String message, @RequestParam String code, Model model) {
		model.addAttribute("message", message);
		model.addAttribute("code", code);
		return "fail";
	}
}
