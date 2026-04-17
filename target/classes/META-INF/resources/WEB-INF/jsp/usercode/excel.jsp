<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<%
response.setHeader("Content-Disposition","attachment;filename=code.xls");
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

				<th style="width: 15%">코드</th>
				<th style="width: *">코드명</th>
				<th style="width: 20%">대분류</th>
				<th style="width: 20%">중분류</th>
				<th style="width: 20%">소분류</th>





			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${listview}" varStatus="status">


				<tr>

					<td>${listview.code}</td>

					<td>${listview.codename}</td>
					<td>${listview.code1}</td>

					<td>${listview.code2}</td>

					<td>${listview.code3}</td>




				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>