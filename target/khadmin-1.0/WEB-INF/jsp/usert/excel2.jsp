<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<%
response.setHeader("Content-Disposition","attachment;filename=tutor.xls");
%>
<!DOCTYPE html>
<html class=" ">
<head>
<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<style>
td {
	mso-number-format: "@";
	border: 1px solid #111111;
}
</style>
</head>
<body class=" ">


	<table class="table">
		<thead>
			<tr>

				<th>아이디</th>
				<th>이름</th>
				<th>이메일</th>
				<th>연락처</th>
				<th>운영강좌수</th>





			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${listview}" varStatus="status">


				<tr>

					<td>${listview.userid}</td>
					<td><c:out value="${listview.username}" /></td>
					<td><c:out value="${listview.email}" /></td>
					<td><c:out value="${listview.mobile}" /></td>
					<td><c:out value="${listview.ttcnt}" /></td>




				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>