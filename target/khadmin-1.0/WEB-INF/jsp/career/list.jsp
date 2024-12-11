<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="careerList">
	<!-- START CONTENT -->
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">FAQ</h2>


						<table style="width: 100%; border-collapse: collapse">
							<tr>


								<td class="td_h">질문</td>
								<td class="td_d"><input type="text" name="question"
									style="width: 100%" value="${searchVO.question}"></td>

								<td class="td_h">답변</td>
								<td class="td_d"><input type="text" name="answer"
									style="width: 100%" value="${searchVO.answer}"></td>



								
								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>

									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button></td>

							</tr>
						</table>


					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<table class="table">
									<thead>
										<tr>
											<th style="width:5%">#</th>

											<th style="width:35%">질문</th>
											<th style="width:*">답변</th>



										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>


												<td><a href="careerRead?sn=${listview.idx}">${listview.subject}</a></td>
												<td><c:out value="${listview.content}" /></td>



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
									document.form1.submit();
								}

								function fn_formGo() {

									document.form1.action = "careerForm";
									document.form1.submit();

								}
							</script>
<!-- END CONTENT -->

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

