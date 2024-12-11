<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="productList">

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">교재 관리</h2>


						<table style="width: 100%; border-collapse: collapse">
							<tr>

								<td class="td_h">교재명</td>
								<td class="td_d"><input type="text" name="prdname"
									style="width: 95%" value="${searchVO.prdname}"></td>




								<td class="td_h">분류명</td>
								<td class="td_d"><select class="form-control"
									name="catcode" id="catcode" style="width: 250px">
										<option value="">::선택::</option>
										<c:forEach var="catlist" items="${catlist}" varStatus="status">
											<option value="${catlist.catcode}"
												<c:if test="${catlist.catcode eq searchVO.catcode}">selected</c:if>>${catlist.catname}</option>
										</c:forEach>
								</select></td>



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
											<th>#</th>


											<th>교재명</th>
											<th>가격</th>

											<th>프린트물 여부</th>
											<th>노출여부</th>

											<th>교재이미지</th>



										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>


												<td><a href="productRead?prdcode=${listview.prdcode}"><c:out
															value="${listview.prdname}" /></a></td>
												<td><fmt:formatNumber value="${listview.sellprice}"
														pattern="\#,###" /></td>



												<td>${listview.pirnt}</td>
												<td>${listview.showset}</td>


												<td><img
													src='https://www.khenglish.kr/admin/data/prdimg/${listview.prdimg_r}'
													width="60"></td>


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

		if (document.form1.catcode.value != "") {

			document.form1.action = "productForm";
			document.form1.submit();

		} else {
			alert("분류를 선택하세요.");
		}

	}
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

