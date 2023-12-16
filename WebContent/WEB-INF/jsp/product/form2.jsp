<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" action="prdsellSave" method="post"
	enctype="multipart/form-data">
	<input name="sn" type="hidden" value="${faqinfo.sn}">
	<input name="idx" type="hidden" value="${faqinfo.idx}">

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">교재 판매 상세</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">




								<table id="customers">

									<tr>


										<td class="tdl" style="width: 15%">신청아이디</td>

										<td style="width: 35%">${faqinfo.send_id}</td>

										<td class="tdl" style="width: 15%">신청자명</td>

										<td style="width: 35%">${faqinfo.send_name}</td>

									</tr>

									<tr>

										<td class="tdl" style="width: 15%">주문번호</td>

										<td style="width: 85%" colspan="3">${faqinfo.orderid}</td>
									</tr>

									<tr>


										<td class="tdl" style="width: 15%">교재명</td>

										<td style="width: 85%" colspan="3">${faqinfo.prdname}</td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">수령자명</td>

										<td style="width: 35%">${faqinfo.rece_name}</td>

										<td class="tdl" style="width: 15%">수령자연락처1</td>

										<td style="width: 35%">${faqinfo.rece_tphone}</td>

									</tr>

									<tr>

										<td class="tdl" style="width: 15%">수령주소</td>

										<td style="width: 85%" colspan="3">${faqinfo.rece_address}</td>
									</tr>

									<tr>


										<td class="tdl" style="width: 15%">택배번호</td>

										<td style="width: 35%"><input name="opttitle7"
											type="text" value="${faqinfo.opttitle7}"
											class="form-control"></td>

										<td class="tdl" style="width: 15%">택배배송일자</td>

										<td style="width: 35%"><input name="optcode7"
											type="text" value="${faqinfo.optcode7}"
											class="form-control datepicker" data-format="yyyy-mm-dd"></td>

									</tr>


								</table>


								<div class="form-group" style="margin-top: 10px">

									<button type="button" class="btn btn-gray"
										onclick="fn_formRtn()">목록</button>

									<button type="button" class="btn btn-purple"
										onclick="fn_formDel()">주문취소</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formSv()">저장</button>

								</div>

							</div>


						</div>
					</div>
				</section>
			</div>





		</section>
	</section>
	<!-- END CONTENT -->

</form>


<script>
	function fn_formSv() {
		document.form1.submit();
	}
	
	function fn_formRtn() {
		document.formList.submit();
	}

	function fn_formDel() {
		if(confirm("주문 삭제 하겠습니까?")){
		document.form1.action = "prdsellDel";
		document.form1.submit();
		}
	}
</script>

<form name="formList" action="basketList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />