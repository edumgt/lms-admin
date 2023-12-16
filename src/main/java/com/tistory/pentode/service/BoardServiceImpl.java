package com.tistory.pentode.service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.ultarischool.sms.SmsSvc;



@Service("boardService")
public class BoardServiceImpl implements BoardService {

	@Autowired
	private SmsSvc smsSvc;

	@Override
	public void testJobMethod4() {

		String suburl = "https://biz.moashot.com/ext/api/sendTalk.asp";
		String fromNumber = "07076883655";
		
		String toNumber = "01098183974";
		String template_code = "nurse_003";
		
		String username = "신용범";
		String prdname = "GOOD Morning";
		
		String delcom = "현대 택배";
		String delno = "01098183974";
		
		
		
		
		
		String testmsg = "{\"uid\": \"hongjimun\",\"pwd\": \"info123!@#\",\"fromNumber\": \""
		
				+ fromNumber + "\",\"senderKey\": \"35906cf4342a7f7f33f0a80ba57b2c600962bef5\", \r\n " + 
				"\"template_code\": \""
		
				+ template_code + "\",\"title\": \"테스트\",\"messages\": \r\n " + 
				"[{\"indexCode\": \"001\",	\"toNumber\": \""
				
				+ toNumber + "\", \r\n " + 
				
				"\"text\": \"안녕하세요 널스에듀입니다.\\r\\n#"
				
				+ username + "#님의 상품 발송 안내드립니다.\\r\\n▶ 상품명 : #"
				
				+ prdname + "#\\r\\n▶ 택배사 :#"
				
				+ delcom + "#\\r\\n▶ 운송장번호 : #"
				
				+ delno + "#\\r\\n택배사의 배송이 시작되면 배송진행 상태 확인이 가능합니다.\\r\\n감사합니다.\", \r\n" + 
				
				"\"buttons\": [ \r\n" + 
				"{\"button_type\": \"DS\",\"button_name\": \"배송 조회하기\"} \r\n" + 
				"] } ] } \r\n" + 
				"";
  
        
        
        HttpURLConnection conn;
        String result = "";
        String error = "";

        URL url;
		try {
			url = new URL(suburl);
			
			try {
				conn = (HttpURLConnection) url.openConnection();
				conn.setConnectTimeout(5000);
		        
				conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
		        
		        
		        conn.setDoOutput(true);
		        conn.setDoInput(true);
		        conn.setRequestMethod("POST");
		        OutputStream os = conn.getOutputStream();
		        
		        
		        os.write(testmsg.getBytes("UTF-8"));
		        
		        
		        
		        os.close();
		        
		        InputStream in = new BufferedInputStream(conn.getInputStream());
		        result = org.apache.commons.io.IOUtils.toString(in, "UTF-8");
		        in.close();
		        conn.disconnect();
			
			
			} catch (IOException e) {
				error += e.getMessage();
				e.printStackTrace();
			}
	        
		
		
		} catch (MalformedURLException e) {
			error += e.getMessage();
			e.printStackTrace();
		}

	}

	

	@Override
	public void testJobMethod3() {

		

	}

	@Override
	public void testJobMethod() {
		
		com.ultarischool.sms.sms user1 = new com.ultarischool.sms.sms();

		

		user1 = smsSvc.selectCosUserNot2();

		if (user1 != null) {

			String suburl = "https://biz.moashot.com/ext/api/sendTalk.asp";
			String fromNumber = "07076883655";
			
			String toNumber = user1.getHphone();
			String template_code = "nurse_003";
			
			String username = user1.getName();
			String prdname = user1.getPrdname();
			
			String delcom = "미정";
			String delno = user1.getOpttitle7();
			
			
			
			
			
			String testmsg = "{\"uid\": \"hongjimun\",\"pwd\": \"info123!@#\",\"fromNumber\": \""
			
					+ fromNumber + "\",\"senderKey\": \"35906cf4342a7f7f33f0a80ba57b2c600962bef5\", \r\n " + 
					"\"template_code\": \""
			
					+ template_code + "\",\"title\": \"테스트\",\"messages\": \r\n " + 
					"[{\"indexCode\": \"001\",	\"toNumber\": \""
					
					+ toNumber + "\", \r\n " + 
					
					"\"text\": \"안녕하세요 널스에듀입니다.\\r\\n#"
					
					+ username + "#님의 상품 발송 안내드립니다.\\r\\n▶ 상품명 : #"
					
					+ prdname + "#\\r\\n▶ 택배사 :#"
					
					+ delcom + "#\\r\\n▶ 운송장번호 : #"
					
					+ delno + "#\\r\\n택배사의 배송이 시작되면 배송진행 상태 확인이 가능합니다.\\r\\n감사합니다.\", \r\n" + 
					
					"\"buttons\": [ \r\n" + 
					"{\"button_type\": \"DS\",\"button_name\": \"배송 조회하기\"} \r\n" + 
					"] } ] } \r\n" + 
					"";
	  
	        
	        
	        HttpURLConnection conn;
	        String result = "";
	        String error = "";

	        URL url;
			try {
				url = new URL(suburl);
				
				try {
					conn = (HttpURLConnection) url.openConnection();
					conn.setConnectTimeout(5000);
			        
					conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
			        
			        
			        conn.setDoOutput(true);
			        conn.setDoInput(true);
			        conn.setRequestMethod("POST");
			        OutputStream os = conn.getOutputStream();
			        
			        
			        os.write(testmsg.getBytes("UTF-8"));
			        
			        
			        
			        os.close();
			        
			        InputStream in = new BufferedInputStream(conn.getInputStream());
			        result = org.apache.commons.io.IOUtils.toString(in, "UTF-8");
			        in.close();
			        conn.disconnect();
				
				
				} catch (IOException e) {
					error += e.getMessage();
					e.printStackTrace();
				}
		        
			
			
			} catch (MalformedURLException e) {
				error += e.getMessage();
				e.printStackTrace();
			}

			
		
			smsSvc.upCosUserNot2Status(user1.getIdx());
		
		
		
		}

		

	}
	
	@Override
	public void testJobMethod2() {

		com.ultarischool.sms.sms user1 = new com.ultarischool.sms.sms();

		user1 = smsSvc.selectUserNotSuryo();
		
		if (user1 != null && user1.getUserid() != null && !"".equals(user1.getUserid())) {

			smsSvc.UpUserSuryo(user1.getSn());
		}

	}

}
