<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="CosExUserList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="sn"
		id="sn" value="" /> <input type="hidden" name="srch" id="srch"
		value="SRCH" />
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">취소 목록</h2>
						<div class="actions panel_actions pull-right">
							<ul class="list-unstyled">

								<li style="float: left;">&nbsp;&nbsp;
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>


								</li>
							</ul>
						</div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th>#</th>

											<th>수강생</th>

											<th>종류</th>


											<th style="width: 15%">환불금액</th>

											<th>취소일자</th>



										</tr>
									</thead>
									<tbody>
										<c:forEach var="courseserList" items="${courseserList}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>

												<td>${courseserList.userid}</td>

												<td><c:if test="${!empty courseserList.testname}">
												강좌: ${courseserList.testname}
												</c:if> <c:if test="${!empty courseserList.lecname}">
												시험: ${courseserList.lecname}
												</c:if>
												
												<c:if test="${empty courseserList.lecname and empty courseserList.testname}">
												강좌 또는 시험이 삭제됨
												</c:if>
												</td>

												<td><fmt:formatNumber value="${courseserList.price}"
														pattern="\#,###" /></td>



												<td>${courseserList.wdate}</td>



											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
							<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
						</div>
					</div>
				</section>
			</div>
		</section>
	</section>
</form>



<script>
	function fn_formSubmit() {
		document.form1.action = "CosExUserList";
		document.form1.submit();
	}
</script>
<!-- END CONTENT -->
<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
