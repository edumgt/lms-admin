<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<%
	response.setHeader("Content-Disposition", "attachment;filename=course.xls");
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

				<th>대상단체</th>

				<th>분류명</th>
				<th>강좌명</th>


				<th>강사명</th>

				<th>기준단가</th>

				<th>등록일자</th>

				<th>노출(오픈여부)</th>


				<th>등록강의수</th>


				<th>수강생수</th>





			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${listview}" varStatus="status">


				<tr>

					<td>${listview.elsname}</td>


					<td><c:out value="${listview.large}" /></td>
					<td>${listview.title}</td>


					<td>${listview.ttname}</td>


					<td><fmt:formatNumber value="${listview.price}"
							pattern="\#,###" /></td>


					<td>${listview.wdate}</td>

					<td>${listview.openstatus}</td>

					<td>${listview.cpcnt}</td>

					<td>${listview.cucnt}</td>




				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>


