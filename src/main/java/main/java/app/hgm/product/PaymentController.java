package main.java.app.hgm.product;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import main.java.app.hgm.bbs.bbsExample;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Controller
public class PaymentController {

	@Autowired
	private ProductSvc productSvc;

	private final RestTemplate restTemplate = new RestTemplate();

	private final ObjectMapper objectMapper = new ObjectMapper();

	@PostConstruct
	private void init() {
		restTemplate.setErrorHandler(new ResponseErrorHandler() {
			@Override
			public boolean hasError(ClientHttpResponse response) throws IOException {
				return false;
			}

			@Override
			public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
			}
		});
	}

	private final String SECRET_KEY = "live_sk_OEP59LybZ8BagBPZNJnr6GYo7pRe";
	//private final String SECRET_KEY = "test_sk_OyL0qZ4G1VOZgddwzER3oWb2MQYg";
	

	@RequestMapping({ "paytest" })
	public String paytest(HttpServletRequest request, ProductVO productVO, ModelMap modelMap, HttpSession session,
			bbsExample bExample) {
		
		String domain = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
		modelMap.addAttribute("domain",domain);

		return "paytest";
	}

	@RequestMapping("/paytest2")
	public String confirmPayment(@RequestParam String paymentKey, @RequestParam String orderId,
			@RequestParam Long amount, Model model, HttpSession session, OrderVO orderVO) throws Exception {
		
		

		HttpHeaders headers = new HttpHeaders();

		headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString((SECRET_KEY + ":").getBytes()));
		headers.setContentType(MediaType.APPLICATION_JSON);

		Map<String, String> payloadMap = new HashMap<>();
		payloadMap.put("orderId", orderId);
		payloadMap.put("amount", String.valueOf(amount));

		HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(payloadMap), headers);

		ResponseEntity<JsonNode> responseEntity = restTemplate
				.postForEntity("https://api.tosspayments.com/v1/payments/" + paymentKey, request, JsonNode.class);

		if (responseEntity.getStatusCode() == HttpStatus.OK) {
			JsonNode successNode = responseEntity.getBody();
			model.addAttribute("orderId", successNode.get("orderId").asText());
			String secret = successNode.get("secret").asText(); // 가상계좌의 경우 입금 callback 검증을 위해서 secret을 저장하기를 권장함

			String userid = "";
			if (session.getAttribute("USERID") != null) {
				userid = (String) session.getAttribute("USERID");
			}
			String orderid = successNode.get("orderId").asText();

			orderVO.setOrderid(orderid);
			orderVO.setSend_id(userid);

			orderVO.setPay_method("PC");


			return "order/success";

		} else {
			JsonNode failNode = responseEntity.getBody();
			model.addAttribute("message", failNode.get("message").asText());
			model.addAttribute("code", failNode.get("code").asText());
			return "paytest3";
		}
	}

	@RequestMapping("/paytest3")
	public String failPayment(@RequestParam String message, @RequestParam String code, Model model) {
		model.addAttribute("message", message);
		model.addAttribute("code", code);
		return "paytest3";
	}

	@RequestMapping("/virtual-account/callback")
	@ResponseStatus(HttpStatus.OK)
	public void handleVirtualAccountCallback(@RequestBody CallbackPayload payload) {
		if (payload.getStatus().equals("DONE")) {
			// handle deposit result
		}
	}

	private static class CallbackPayload {
		public CallbackPayload() {
		}

		private String secret;
		private String status;
		private String orderId;

		public String getSecret() {
			return secret;
		}

		public void setSecret(String secret) {
			this.secret = secret;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getOrderId() {
			return orderId;
		}

		public void setOrderId(String orderId) {
			this.orderId = orderId;
		}
	}
}
