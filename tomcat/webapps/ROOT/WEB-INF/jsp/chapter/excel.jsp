<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<%
	response.setHeader("Content-Disposition", "attachment;filename=chapter.xls");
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
				<th>과정명</th>
				<th>강의번호</th>
				<th>강의명</th>

				<th>러닝타임(분)</th>

				<th>맛보기여부</th>
				<th>미리보기</th>





			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${courseList}" varStatus="status">


				<tr>

					<td>${listview.cotitle}</td>


					<fmt:parseNumber var="num1" value="${listview.ord / 1000}" integerOnly="true" />
					<td><c:out value="${num1}" />-<c:out value="${listview.ord % 1000}" /></td>


					<td>${listview.chaptitle}</td>

					<td>${listview.runtime}</td>

					<td>${listview.prv}</td>
					<td style="font-size: 12px"><a href="${listview.mp4url}"
						target="_new">${listview.mp4url}</a></td>




				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>


