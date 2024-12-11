<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<%
	response.setHeader("Content-Disposition", "attachment;filename=courseuser.xls");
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

				<th>수강생</th>
				<th>시험명</th>
				<th>구매가</th>

				
				<th>신청일자</th>







			</tr>
		</thead>
		<tbody>
			<c:forEach var="courseserList" items="${courseserList}"
				varStatus="status">


				<tr>

					<td>${courseserList.username}(${courseserList.userid})</td>
					<td>${courseserList.title}</td>
					<td><fmt:formatNumber value="${courseserList.price}"
							pattern="\#,###" /></td>


					<td>${courseserList.wdate}</td>


				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>


