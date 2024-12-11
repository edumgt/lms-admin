<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="slbannerList">

	<!-- START CONTENT -->
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">슬라이딩 대배너 목록</h2>

						<div class="pull-right" style="padding-top: 10px">

							<ul class="list-unstyled" style="width: 100%">

								<li style="float: left;padding-right:10px">
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button>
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
											<th style="width: 5%">#</th>
											<th style="width: 25%">대문구</th>
											<th style="width: 25%">소문구</th>
											<th style="width: 25%">링크주소</th>
											<th style="width: *">이미지</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>

												<td><a href="slbannerRead?sn=${listview.sn}">${listview.title}</a>
												</td>
												<td>${listview.subtitle}</td>
												<td>${listview.info}</td>
												<td>
												
												<img src="https://www.khenglish.kr/admin/${listview.img1}" style="width: 300px">
												</td>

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
			function fn_formGo() {
				location.href = "slbannerForm";
			}
		</script>

		<script>
			function fn_readGo(_a) {
				document.form1.sn.value = _a;
				document.form1.action = "slbannerRead";
				document.form1.submit();
			}
		</script>

<script>
							function fn_formSubmit() {
								document.form1.submit();
							}
						</script>
<!-- END CONTENT -->

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

