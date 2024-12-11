<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<form id="form1" name="form1" method="post">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}" />" /> <input
		type="hidden" name="id" id="id" value="" />

	<!-- START CONTENT -->
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">

					<header class="panel_header">
						<h2 class="title pull-left">진도율리스트</h2>
						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">과정선택</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 300px; padding: 10px" name="code2">
										<option value="">::과정 선택::</option>
										<c:forEach var="courseList2" items="${courseList2}"
											varStatus="status">
											<option
												<c:if test="${courseList2.cosn eq searchVO.code2}">selected</c:if>
												value=<c:out value="${courseList2.cosn}"/>><c:out
													value="${courseList2.cotitle}" /></option>
										</c:forEach>
								</select></td>

								<td class="td_h">수강생명</td>
								<td class="td_d"><input type="text" name="username"
									style="width: 95%" value="${searchVO.username}"></td>




								<td class="td_h">수강생아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>


								<td class="td_d">
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>

								</td>
							</tr>
						</table>
					</header>

					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<table class="table">
									<thead>
										<tr>


											<th style='width: 5%'>#</th>

											<th style="width: 15%">수강생</th>
											<th style="width: *%">강좌명(코드)</th>
											<th style="width: 15%">강의명(일련번호)</th>

											<th style="width: 10%">제한시간(2배)</th>
											<th style="width: 10%">수강시간</th>
											<th style="width: 10%">디바이스</th>
											<th style="width: 15%">수강일시</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">

											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>
												<td style="text-align: center">${listview.memid}</td>
												<td style="text-align: center">${listview.lecname}(${listview.leccode})</td>
												<td style="text-align: center">${listview.movname}(${listview.midx})</td>
												<td style="text-align: center">${listview.total}</td>
												<td style="text-align: center">${listview.play}</td>
												<td style="text-align: center">${listview.type}</td>
												<td style="text-align: center">${listview.wdate}</td>




											</tr>
										</c:forEach>
									</tbody>
								</table>

							</div>



							<div class="col-md-12 col-sm-12 col-xs-12"
								style='border-top: 2px solid #d8d8d8; padding-top: 20px;'>


								<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />

							</div>



						</div>
					</div>
				</section>
			</div>




		</section>
	</section>


</form>

<script>
			function fn_formSubmit() {
				document.form1.action="RateUserList";
				document.form1.submit();
			}
		</script>



<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />