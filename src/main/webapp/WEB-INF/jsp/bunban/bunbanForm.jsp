<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
				<header class="panel_header">
					<h2 class="title pull-left">반 입력</h2>
					<div class="actions panel_actions pull-right"></div>
				</header>
				<div class="content-body">
					<form name="form1" action="bunbanSave" method="post"
						enctype="multipart/form-data">
						<input name="cu_kind" type="hidden" value="고등부"> <input
							name="cu_category" type="hidden" value="문법">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<table id="customers">
									<tr>


										<td class="tdl" style="width: 15%">반 번호</td>

										<td style="width: 35%">-
										</td>

										<td class="tdl" style="width: 15%">대상</td>

										<td style="width: 35%" ><input name="cu_explan"
											type="text" class="form-control" value="" 
											style="width: 100%"></td>

									</tr>
									<tr>
										<td class="tdl" style="width: 15%">반 이름</td>

										<td style="width: 35"><input name="cu_memo" type="text"
											class="form-control" 
											style="width: 100%"
											value="" ></td>


										<td class="tdl">기간</td>

										<td><input name="cu_use_day" type="text"
											class="datepicker" data-format="yyyy-mm-dd"
											value="${couponInfo.cu_use_day}"
											style="width: 150px; padding: 5px"> ~<input
											name="cu_use_time" type="text"
											value="<c:out value="${couponInfo.cu_use_time}"/>"
											class="datepicker" data-format="yyyy-mm-dd"
											style="width: 150px; padding: 5px"></td>
									</tr>
									<tr>

										<td class="tdl">강사</td>

										<td><input name="cu_opt1" type="text"
											class="form-control" value="" 
											style="width: 100%"></td>

										<td class="tdl">비고</td>

										<td><input name="cu_opt5" type="text"
											class="form-control" value="" 
											style="width: 100%"></td>
									</tr>
									
									


								</table>

								

								<div class="form-group" style="margin-top:20px">
									<button type="button" class="btn btn-gray"
										onclick="fn_formRtn()">목록</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formSv()">저장</button>
								</div>

							</div>

						</div>
					</form>
					<script>
						function fn_formSv() {
							if (document.form1.cu_explan.value == ""
									|| document.form1.cu_memo.value == "") {
								alert("중요 정보 입력 바랍니다.");

							} else {
								document.form1.submit();
							}

						}
						function fn_formRtn() {
							document.formList.submit();

						}
					</script>
				</div>
			
		</div>

	</section>
</section>

<form name="formList" action="bunbanList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
