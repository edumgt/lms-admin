<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>


<html>
<body style="font-size:15px;padding:5px;background-color:#fefefe">
<form action="kkotest211" method="post" name="form1">

발신자번호 : <input name="fromNumber" type="text" value="07076883655" readonly style="width:200px;height:30px" /><br>


발신자키 : <input name="senderKey" type="text" value="35906cf4342a7f7f33f0a80ba57b2c600962bef5" 
style="width:200px;height:30px" /><br>

템플릿코드: <input name="template_code" type="text" value="nurse_002" style="width:200px;height:30px" /><br>
<span style="color:#ee1111">승인된 템플릿만 가능 합니다.미승인 템플릿 등 전송 시 계약 취소 됩니다.</span><br><br>



<hr>
템플릿 테스트 용<br>
수신자명: <input name="username"  type="text" style="width:150px;height:30px"><br><br>

수신자휴대폰번호: <input name="toNumber" 
type="text" style="width:200px;height:30px"><br>
<span style="color:#ee1111">카카오톡 가입자만 수신가능합니다.</span><br><br>
<hr>



<input type="submit" name="보내기" style="background-color:#fff;width:250px;height:30px">
</form>
</body>
</html>