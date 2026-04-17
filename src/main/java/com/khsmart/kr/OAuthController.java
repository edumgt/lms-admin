package com.khsmart.kr;

import java.io.BufferedReader;
import java.io.BufferedWriter;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

import java.util.Map;
import java.util.Scanner;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.web.client.RestTemplate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;


@Controller
public class OAuthController {


	@RequestMapping("/kko1")
	public String kko1(@RequestParam("code") String code, HttpSession session) {

		String accessToken = "";
		String refreshToken = "";
		String requestURL = "https://kauth.kakao.com/oauth/token";

		try {
			URL url = new URL(requestURL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();

			conn.setDoOutput(true);
			conn.setRequestMethod("POST");

			BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(conn.getOutputStream()));

			// String sb = "grant_type=authorization_code" +
			// "&client_id=2432d4b95a89efb4704fcbe97aaf4ffe"
			// + "&redirect_uri=http://www.khenglish.kr/kko1" + "&code=" + code;

			String sb = "grant_type=authorization_code&client_id=767d4c7a76c42d0b927b0b2c27de3cbc"
					+ "&redirect_uri=https://www.khenglish.kr/kko1&code=" + code;

			bufferedWriter.write(sb);
			bufferedWriter.flush();

			this.responseCode = conn.getResponseCode();
			// System.out.println("responseCode : " + responseCode);

			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			String line = "";
			StringBuilder result = new StringBuilder();

			while ((line = bufferedReader.readLine()) != null) {
				result.append(line);
			}
			// System.out.println("response body : " + result);

			JsonElement element = JsonParser.parseString(result.toString());

			accessToken = element.getAsJsonObject().get("access_token").getAsString();
			refreshToken = element.getAsJsonObject().get("refresh_token").getAsString();

			// System.out.println("accessToken : " + accessToken);
			// System.out.println("refreshToken : " + refreshToken);

			bufferedReader.close();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		
		String result1 = "";
		result1 = this.createKakaoUser(accessToken);
		
		
		JsonElement element1 = JsonParser.parseString(result1.toString());
		String kkoid = element1.getAsJsonObject().get("id").getAsString();
		JsonObject kakaoAccount = element1.getAsJsonObject().get("kakao_account").getAsJsonObject();
		String email = kakaoAccount.getAsJsonObject().get("email").getAsString();
		
		
		session.setAttribute("KAKAOINFO", email);
		session.setAttribute("KAKAOID", kkoid);


		return "usert/k1";

	}

	public String createKakaoUser(String token) {

		String reqURL = "https://kapi.kakao.com/v2/user/me";
		String result = "";

		try {
			String response = "";
			URL url = new URL(reqURL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			// HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

			conn.setRequestProperty("Authorization", "Bearer " + token.trim());
			// conn.setRequestProperty("Content-Type",
			// "application/x-www-form-urlencoded;charset=utf-8");

			conn.setRequestMethod("GET");
			conn.setDoOutput(true);

			int responseCode = conn.getResponseCode();
			// System.out.println("responseCode : " + responseCode);

			InputStream stream = conn.getErrorStream();
			if (stream != null) {
				try (Scanner scanner = new Scanner(stream)) {
					scanner.useDelimiter("\\Z");
					response = scanner.next();
				}
				System.out.println("error response : " + response);
			}
			BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			String line = "";
			while ((line = br.readLine()) != null) {
				result += line;
			}
			// System.out.println("response body : " + result);

			br.close();

		} catch (IOException e) {
			e.printStackTrace();
		}

		return result;

	}

	public String getAccessToken(String authorizationCode) {

		RestTemplate restTemplate = new RestTemplate();

		MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
		map.add("grant_type", "authorization_code");
		map.add("client_id", "767d4c7a76c42d0b927b0b2c27de3cbc");
		map.add("redirect_uri", "https://www.khenglish.kr/kko1");
		map.add("code", authorizationCode);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(map, headers);

		Map<String, Object> response = restTemplate.postForObject("https://kauth.kakao.com/oauth/token", requestEntity,
				HashMap.class);
		System.out.println("response is {}" + response);

		return response.get("access_token").toString();
	}

	public void getUserInfo(String accessToken) {

		RestTemplate restTemplate = new RestTemplate();

		System.out.println("getUserInfo accessToken is {}" + accessToken);

		HttpHeaders headers = new HttpHeaders();
		// headers.setBearerAuth(accessToken);

		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(headers);

		String response = restTemplate.postForObject("https://kapi.kakao.com/v2/user/me", requestEntity, String.class);
		JsonObject rootObject = JsonParser.parseString(response).getAsJsonObject();
		JsonObject properties = rootObject.getAsJsonObject("properties");
		JsonObject accountObject = rootObject.getAsJsonObject("kakao_account");

		System.out.println(response.toString());

	}

	@GetMapping(path = "/kakaoLogin")
	public ResponseEntity<String> login(@RequestParam("code") String code) {

		String accessToken = this.getAccessToken(code);
		KakaoUserInfo kakaoUserInfo = null;
		if (accessToken != null && !accessToken.isEmpty()) {
			this.getUserInfo(accessToken);

		}

		return ResponseEntity.badRequest().body("Login failed!");
	}

	@ResponseBody
	@GetMapping("/kko3")
	public void kko3(@RequestParam(required = false) String code) {
		System.out.println(code);
	}

	@ResponseBody
	@GetMapping("/nhn3")
	public void nhn3(@RequestParam(required = false) String code) {
		System.out.println(code);
	}

	@ResponseBody
	@GetMapping("/kakaologin")
	public void kakaoLogin(@RequestParam(required = false) String code) {

		String accessToken = this.getKakaoAccessToken(code);
		HashMap<String, Object> userInfo = this.getUserInfo2(accessToken);


	}

	@ResponseBody
	@GetMapping("/kakaocallback")
	public void kakaoCallback(@RequestParam(required = false) String code) {
		
	}

	@ResponseBody
	@GetMapping("/nhn2")
	public void nhn2(@RequestParam(required = false) String code) {
		
	}

	public int responseCode = 0;

	public String getKakaoAccessToken(String code) {
		String accessToken = "";
		String refreshToken = "";
		String requestURL = "https://kauth.kakao.com/oauth/token";

		try {
			URL url = new URL(requestURL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();

			conn.setDoOutput(true);
			conn.setRequestMethod("POST");

			BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(conn.getOutputStream()));

			// String sb = "grant_type=authorization_code" +
			// "&client_id=2432d4b95a89efb4704fcbe97aaf4ffe"
			// + "&redirect_uri=http://www.khenglish.kr/kko1" + "&code=" + code;

			String sb = "grant_type=authorization_code&client_id=767d4c7a76c42d0b927b0b2c27de3cbc"
					+ "&redirect_uri=https://www.khenglish.kr/kko1&code=" + code;

			bufferedWriter.write(sb);
			bufferedWriter.flush();

			this.responseCode = conn.getResponseCode();
			// System.out.println("responseCode : " + responseCode);

			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			String line = "";
			StringBuilder result = new StringBuilder();

			while ((line = bufferedReader.readLine()) != null) {
				result.append(line);
			}
			// System.out.println("response body : " + result);

			JsonElement element = JsonParser.parseString(result.toString());

			accessToken = element.getAsJsonObject().get("access_token").getAsString();
			refreshToken = element.getAsJsonObject().get("refresh_token").getAsString();

			// System.out.println("accessToken : " + accessToken);
			// System.out.println("refreshToken : " + refreshToken);

			bufferedReader.close();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return accessToken;
	}

	public HashMap<String, Object> getUserInfo2(String accessToken) {
		HashMap<String, Object> userInfo = new HashMap<>();
		String postURL = "https://kapi.kakao.com/v2/user/me";

		try {
			URL url = new URL(postURL);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();

			conn.setRequestMethod("POST");

			conn.setRequestProperty("Authorization", "Bearer " + accessToken);

			int responseCode = conn.getResponseCode();
			

			BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			String line = "";
			StringBuilder result = new StringBuilder();

			while ((line = br.readLine()) != null) {
				result.append(line);
			}
			

			JsonElement element = JsonParser.parseString(result.toString());
			JsonObject properties = element.getAsJsonObject().get("properties").getAsJsonObject();
			JsonObject kakaoAccount = element.getAsJsonObject().get("kakao_account").getAsJsonObject();

			String nickname = properties.getAsJsonObject().get("nickname").getAsString();
			String email = kakaoAccount.getAsJsonObject().get("email").getAsString();

			userInfo.put("nickname", nickname);
			userInfo.put("email", email);

		} catch (IOException exception) {
			exception.printStackTrace();
		}

		return userInfo;
	}
}
