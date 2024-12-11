<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%
response.setHeader("Content-Disposition","attachment;filename=st.xls");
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
				<th>회원구분</th>
				<th>아이디</th>
				<th>이름</th>
				<th>가입일</th>
				<th>이메일</th>
				<th>본인전화</th>

				<th>보호자전화</th>
				<th>학교</th>
				<th>학년</th>
				<th>반</th>
				<th>출생연도</th>

				<th>최근접속일</th>

			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${listview}" varStatus="status">


				<tr>


					<c:if test="${ listview.signout eq '탈퇴'}">
						<td>-</td>
						<td>-</td>
						<td>탈퇴회원</td>
						<td>${listview.regdate}</td>
						<td>-</td>
						<td>-</td>
						
						<td>-</td>
						<td>-</td>
						<td>-</td>
						<td>-</td>
						<td>-</td>
						
						<td>${listview.logindate}</td>
					</c:if>

					<c:if test="${ listview.signout ne '탈퇴'}">
						<c:if test="${ listview.memo eq 'Y'}">
							<td>재원생</td>
						</c:if>
						<c:if test="${ listview.memo eq 'N'}">
							<td>온라인회원</td>
						</c:if>

						<td>${listview.userid}</td>
						<td>${listview.username}</td>
						<td>${listview.regdate}</td>
						<td>${listview.email}</td>
						<td>${listview.mobile}</td>

						<td>${listview.job}</td>
						<td>${listview.addinfo3}</td>
						<td>${listview.addinfo4}</td>
						<td>${listview.addinfo5}</td>
						<td>${listview.birthday}</td>

						<td>${listview.logindate}</td>
					</c:if>

				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>
</html>