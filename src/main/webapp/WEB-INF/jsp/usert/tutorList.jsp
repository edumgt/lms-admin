<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<form id="form1" name="form1" method="post" action="tutorList">

		<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="sn"
		id="sn" value="" /> <input type="hidden" name="srch" id="srch"
		value="SRCH" />
		
	<!-- START CONTENT -->
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">강사목록</h2>



						


					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th style="width: 5%">#</th>


											
											<th style="width: 8%">이름</th>
											<th style="width: 8%">아이디</th>
											<th style="width: *">이메일</th>
											<th style="width: 8%">연락처</th>
											<th style="width: 8%">운영강좌수</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="list" items="${tutorList}" varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>


												
												<td><c:out value="${list.username}" /></td>
												<td><c:out value="${list.userid}" /></td>
												<td><c:out value="${list.email}" /></td>
												<td><c:out value="${list.mobile}" /></td>
												<td><c:out value="${list.ttcnt}" /></td>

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
	<!-- END CONTENT -->
</form>

<script>
  function fn_formSubmit() {
    document.form1.action = "tutorList";
    document.form1.submit();
  }
  function fn_formGo() {
    document.form1.action = "tutorForm";
    document.form1.submit();
  }
</script>
<script>
  function fn_formExSubmit() {
    document.form1.action = "tutorExcel";
    document.form1.target = "_hid_edumgt_";
    document.form1.submit();
  }
</script>

<script>
	function fn_orderKey(_a) {
		document.form1.action = "tutorList";
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
