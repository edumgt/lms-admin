<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="etcgoList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="srch"
		id="srch" value="SRCH" />

	<!-- START CONTENT -->
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">보호자 목록</h2>
						
						
						
						<table style="width: 100%; border-collapse: collapse">
							<tr>
								

								<td class="td_h">보호자 이름</td>
								<td class="td_d"><input type="text" name="elsname"
									style="width: 150px" value="${searchVO.elsname}"></td>
									
								

								
								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>
										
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
											<th>#</th>

											<th>보호자 명</th>
											
											<th>보호자 폰번호</th>


											<th>대상인원(명)</th>




										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>



												<td><a href="etcgoRead?sn=${listview.sn}">${listview.elsname}</a></td>

												
												<td><c:out value="${listview.phone}" /></td>

												

												<td><c:if test="${ not empty listview.gocnt }">
												${listview.gocnt}
												</c:if> <c:if test="${ empty listview.gocnt }">
												0
												</c:if> &nbsp;명</td>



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
	document.form1.action="etcgoList";
	document.form1.submit();
}
function fn_formGo() {
document.form1.action = "etcgoForm";
document.form1.submit();
}
</script>

<form id="form2" name="form2" method="post" action="etcgoExcel"
	target="_hid_edumgt_"></form>

<script>
	function fn_formExSubmit() {
		document.form2.submit();
	}
</script>

<!-- END CONTENT -->

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
