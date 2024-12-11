<%@page import="edumgt.common.util.FileUtil"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
<html>
<body style="font-size:15px;padding:5px;background-color:#fefefe">

<form action="" method="post" name="form1">

SMTP 메일서버주소 : <input name="serverurl" type="text" value="" style="width:200px;height:30px" /><br><br>
발신자 아이디 : <input name="userid" type="text" value="" style="width:200px;height:30px" /><br><br>
발신자 비번 : : <input name="userpw" type="text" value="" style="width:200px;height:30px" /><br><br>
테스트 수신자 메일주소 : <input name="rcvmail" type="text" value="" style="width:200px;height:30px" /><br><br>
메일제목 : <input name="title" type="text" value="" style="width:200px;height:30px" /><br><br>
메일내용 : <input name="memo" type="text" value="" style="width:200px;height:30px" /><br><br><br>
<input value="전송" style="width:200px;height:30px" 
type="button" onclick="javascript:alert('메일 전송되었습니다.메일 수발신에 이상이 없으면 하단의 확정 버튼 클릭시 서버에 반영됩니다.')">
<hr>
<input value="확정" style="width:200px;height:30px" 
type="button" ><br>

</form>
</body>
</html>