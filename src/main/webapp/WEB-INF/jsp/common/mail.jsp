<%@ page language="java" contentType="text/html; charset=UTF-8"  pageEncoding="UTF-8"%>
<%@ page import="java.util.Properties"%>
<%@ page import="javax.activation.DataHandler"%>
<%@ page import="javax.activation.FileDataSource"%>
<%@ page import="javax.mail.*"%>
<%@ page import="javax.mail.Message"%>
<%@ page import="javax.mail.MessagingException"%>
<%@ page import="javax.mail.Multipart"%>
<%@ page import="javax.mail.Session"%>
<%@ page import="javax.mail.Transport"%>
<%@ page import="javax.mail.internet.InternetAddress"%>
<%@ page import="javax.mail.internet.MimeBodyPart"%>
<%@ page import="javax.mail.internet.MimeMessage"%>
<%@ page import="javax.mail.internet.MimeMultipart"%>
<%@ page import="javax.mail.internet.MimeUtility"%>
<%@ page import="java.util.*"%>
<%@ page import="edumgt.common.util.MyAuthenticator"%>

<%
	String host = "smtp.mailplug.co.kr"; 
	
	
	String port = "465";
	
	
	String subject = "SMTP 테스트임니다2";
	String content = "SMTP 테스트임니다2. <p>이 메시지를 받으시는 분은 응답을 해 주시기 바랍니다. 위은진 매니저님 반갑습니다";
      
    try{
		
        
        Properties props = new Properties(); 
		
		//SSL 사용일때
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
		props.put("mail.smtp.socketFactory.port", port);
		props.put("mail.smtp.ssl.enable", "true");

        

		props.put("mail.smtp.host", host);
        
        props.put("mail.smtp.socketFactory.fallback", "false");
        props.put("mail.smtp.debug", "true");
        props.put("mail.smtp.auth", "true");
        
		MyAuthenticator auth = new MyAuthenticator("khsmartcampus@iei.or.kr", "1q2w3e4r%T");
      	Session mailSession = Session.getInstance(props, auth);
          
        Message msg = new MimeMessage(mailSession);
        msg.setFrom(new InternetAddress("khsmartcampus@iei.or.kr", MimeUtility.encodeText("알리미","UTF-8","B")));
        InternetAddress[] address = {new InternetAddress("info@edumgt.co.kr")};
        
        msg.setRecipients(Message.RecipientType.TO, address);
        
        msg.setSubject(subject);
        msg.setSentDate(new java.util.Date());
        
        MimeBodyPart mbp1 = new MimeBodyPart();
        mbp1.setContent(content,"text/html;charset=euc-kr"); 
        
        Multipart mp = new MimeMultipart();
        mp.addBodyPart(mbp1);
        
        msg.setContent(mp);
        Transport.send(msg); 
		
    } 
    
    catch ( Exception e ) {
    	e.printStackTrace();
        System.out.println("error : " + e.getMessage());
    }
	
%>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>KH정보교육원 RAD :: 학사관리</title>



</head>
<body>
	Test Send Mail (SMTP)
</body>

</html>