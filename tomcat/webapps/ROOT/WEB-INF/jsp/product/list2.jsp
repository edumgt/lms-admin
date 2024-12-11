<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="basketList">

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">교재주문관리</h2>


						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">구매자아이디</td>
								<td class="td_d"><input type="text" name="send_id"
									style="width: 95%" value="${searchVO.send_id}"></td>

								<td class="td_h">구매자이름</td>
								<td class="td_d"><input type="text" name="send_name"
									style="width: 95%" value="${searchVO.send_name}"></td>

								<td class="td_h">교재명</td>
								<td class="td_d"><input type="text" name="prdname"
									style="width: 95%" value="${searchVO.prdname}"></td>

								<td class="td_h">-</td>
								<td class="td_d">-</td>




								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>


									&nbsp;&nbsp;<a href="javascript:fn_formExcel()"><img
										src="images/excel.png"></a>&nbsp;&nbsp;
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
											<th>주문일련번호</th>
											<th>구매아이디(이름)</th>
											<th>교재명(교재코드)</th>
											<th>구매가격</th>
											<th>주문일자</th>
											<th>배송(다운)일자</th>
											

										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>

												<td>${listview.idx}<!-- a href="basketOne?sn=${listview.idx}">${listview.idx}</a -->
												</td>

												<td>${listview.send_id}(${listview.send_name})</td>

												<td>${listview.prdname}(${listview.prdcode})</td>

												<td><fmt:formatNumber value="${listview.prdprice}"
														pattern="\#,###" /></td>

												<td>${listview.wdate}</td>
												<td>${listview.deliver_date}</td>

												


											</tr>
										</c:forEach>
									</tbody>
								</table>

							</div>


							<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />




							<script>
								function fn_formSubmit() {
									document.form1.submit();
								}

								function fn_formGo() {

									document.form1.action = "productForm";
									document.form1.submit();

								}
								
								function fn_formExcel() {
									
									document.form1.action = "ordbookExcel";
									document.form1.submit();
									

								}
							</script>


						</div>
					</div>
				</section>
			</div>

		</section>
	</section>

</form>
<!-- END CONTENT -->

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

