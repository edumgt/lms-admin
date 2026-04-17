<%@ page language="java" contentType="application/vnd.ms-excel;charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%
response.setHeader("Content-Disposition","attachment;filename=abcd0001.xls");
%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<style>
td{mso-number-format: "@";border:1px solid #333;}
</style>
</head>
<body>
	<table>
		<thead>
			<tr>
				

				<th >책코드</th>
				<th >구매자아이디</th>
				<th >구매자명</th>
				
				
				<th >배송일(다운로드)</th>

				<th >결제주문번호</th>
				
				
				<th >교재명</th>
				
				<th >휴대폰</th>
				<th >이메일</th>
				



			</tr>
		</thead>
		<tbody>
			<c:forEach var="listview" items="${listview}" varStatus="status">

				<tr>
					

					<td>${listview.prdcode}</td>
					<td>${listview.send_id}</td>
					<td>${listview.username}</td>
					
					
					<td>${listview.deliver_date}</td>
					
					<td>${listview.orderid}</td>
					
					<td>${listview.prdname}</td>

					<td>${listview.hphone}</td>
					<td>${listview.mail}</td>
					


				</tr>
			</c:forEach>
		</tbody>
	</table>

</body>

</html>


