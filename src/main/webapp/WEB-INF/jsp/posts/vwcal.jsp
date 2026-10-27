<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html class=" ">
<head>
<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<title>Calendar</title>
<meta name="viewport"
	content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/edumgt.css" rel="stylesheet" type="text/css" />
<link href="assets/css/ui-modern.css" rel="stylesheet" type="text/css" />
<script src="assets/js/ui-modern.js" defer></script>
</head>
<body>
<script>
function fullscreen() {
	
	var width = 700;
    var height = 560;
  
  window.resizeTo(width,height);
  window.moveTo(((screen.width - width) / 2), ((screen.height - height) / 2) - 150 ); 
  window.focus();
  
 
}
fullscreen();
</script>

	<c:if test="${mvo.status eq '삭제'}">
		<script>
			function closeW() {

				opener.location.reload();
				window.close();

			}
			closeW();
		</script>
	</c:if>


	<div id="login_div" class="main-div">


		<form name="form1" action="calSave" method="post"
			enctype="multipart/form-data">

			<input type="hidden" name="adminuid" value="${sessionScope.USERID}"> 
			<input type="hidden" name="customerid" value="${sessionScope.USERID}"> 
			<input type="hidden" name="userid" value="${sessionScope.USERID}"> 
			<input type="hidden" name="cuemail" value="${sessionScope.USERID}@khenglish.kr"> 
			
			<input type="hidden" name="ymd" value="${mvo.ymd}">
			<input type="hidden" name="prgcode" value="${mvo.prgcode}">
			<input type="hidden" name="status" value="1">
			
			<input name="sn" type="hidden" value="${mvo.sn}">

			<table style="width: 100%; border-collapse: collapse">

				<tr>
					<td width="15%" class="td_h" style="height: 30px; text-align: center">제목</td>
					<td width="*" colspan="3" class="td_d"><input type="text" name="cuhp"
						style="width: 95%; height: 30px" 
						<c:if test="${!empty mvo.title}">
						value="${mvo.title}"
						</c:if>
						
						<c:if test="${empty mvo.title}">
						value="${mvo.cuhp}"
						</c:if>
						
						></td>
				</tr>

				<tr>
					<td width="15%" class="td_h" style="height: 30px; text-align: center">메모</td>
					<td width="*" colspan="3" class="td_d"><textarea name="cumemo"
							style="width: 95%; height: 250px; font-family: '맑은 고딕', verdana, san-serif;">${mvo.cumemo}</textarea>
					</td>
				</tr>

				<tr>
					<td width="15%" class="td_h" style="height: 30px; text-align: center">년도</td>
					<td width="35%" class="td_d"><select name="yyyy"
						style="width: 120px; padding: 5px">
							<%
								for (int i = 2023; i < 2026; i++) {
							%>
							<c:set var="yyyy">0<%=i%></c:set>
							<option value="<%= i %>"
								<c:if test="${mvo.yyyy eq yyyy}">selected</c:if>><%=i%>
								년도
							</option>
							<%
								}
							%>
					</select></td>
				
					<td width="15%" class="td_h" style="height: 30px; text-align: center">월</td>
					<td width="35%" class="td_d"><select name="mm"
						style="width: 120px; padding: 5px">
							<%
								for (int i = 1; i < 13; i++) {
							%>

							<%
								if (i < 10) {
							%>
							<c:set var="mm">0<%=i%></c:set>
							<option value="0<%= i %>"
								<c:if test="${mvo.mm eq mm}">selected</c:if>>0<%=i%> 월
							</option>
							<%
								} else {
							%>
							<c:set var="mm"><%=i%></c:set>
							<option value="<%= i %>"
								<c:if test="${mvo.mm eq mm}">selected</c:if>><%=i%> 월
							</option>
							<%
								}
							%>

							<%
								}
							%>
					</select></td>
				</tr>

				<tr>
					<td width="15%" class="td_h" style="height: 30px; text-align: center">일자</td>
					<td width="35%" class="td_d"><select name="dd"
						style="width: 120px; padding: 5px">
							<%
								for (int i = 1; i < 32; i++) {
							%>


							<%
								if (i < 10) {
							%>
							<c:set var="dd">0<%=i%></c:set>
							<option value="0<%= i %>"
								<c:if test="${mvo.dd eq dd}">selected</c:if>>0<%=i%> 일
							</option>
							<%
								} else {
							%>
							<c:set var="dd"><%=i%></c:set>
							<option value="<%= i %>"
								<c:if test="${mvo.dd eq dd}">selected</c:if>><%=i%> 일
							</option>
							<%
								}
							%>

							<%
								}
							%>
					</select></td>
				
					<td width="15%" class="td_h" style="height: 30px; text-align: center">시간대</td>
					<td width="35%" class="td_d"><select name="hh"
						style="width: 120px; padding: 5px">

							<%
								for (int i = 10; i < 21; i++) {
							%>
							<c:set var="hh"><%=i%></c:set>


							<%
								if (i < 10) {
							%>
							<option value="0<%= i %>"
								<c:if test="${mvo.hh eq hh}">selected</c:if>>0<%=i%> 시
							</option>
							<%
								} else {
							%>
							<option value="<%= i %>"
								<c:if test="${mvo.hh eq hh}">selected</c:if>><%=i%> 시
							</option>
							<%
								}
							%>

							<%
								}
							%>
					</select> <input type="hidden" name="mi" value="0"></td>
				</tr>



				
				<tr>
					<td colspan="4"
						style="padding: 15px; border: 0px; text-align: right;width:100%">
						
						<span class="btn btn-primary " style="cursor:pointer"
									onclick="up222()">저장</span>
						
						&nbsp;
						
						<span class="btn btn-primary " style="cursor:pointer"
									onclick="del()">삭제</span>
									
						&nbsp;
						
						<span class="btn btn-primary " style="cursor:pointer"
									onclick="javacript:window.close()">닫기</span>
					</td>
				</tr>
				
				

			</table>

		</form>

	</div>

	<script>
		function up222() {
				document.form1.action = "calSave";
				document.form1.submit();

		}

		function del() {

			if (confirm("삭제하시겠습니까?")) {

				document.form1.action = "calDel";
				document.form1.submit();

			} else {

			}
		}
	</script>




</body>

</html>


