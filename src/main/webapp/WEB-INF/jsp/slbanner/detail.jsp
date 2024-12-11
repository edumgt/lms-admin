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
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">슬라이딩배너 등록</h2>

				</header>
				<div class="content-body">


					<form name="form1" action="slbannerSave" method="post"
						enctype="multipart/form-data">

						<input type="hidden" name="sn" value="${hpbanner.sn}">


						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table id="customers">
									<tr>


										<td class="tdl" style="width: 15%">대문구</td>

										<td style="width: 85%"><input type="text"
											class="form-control" name="title" value="${hpbanner.title}"></td>
									</tr>
									
									<tr>


										<td class="tdl" style="width: 15%">소문구</td>

										<td style="width: 85%"><input type="text"
											class="form-control" name="subtitle" value="${hpbanner.subtitle}"></td>
									</tr>
									<tr>

										<td class="tdl" style="width: 15%">배너 링크</td>
										<td style="width: 85%"><input name="info" type="text"
											class="form-control" value="${hpbanner.info}"></td>
									</tr>

									<tr>


										<td class="tdl" style="width: 15%">배너이미지</td>
										<td style="width: 85%"><input type="file"
											name="img1file" /> <c:if test="${ !empty hpbanner.img1 }">
												<img src="/admin/${hpbanner.img1}" style="width: 300px">
											</c:if></td>






									</tr>
								</table>

							</div>

						</div>


						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray" onclick="fn_formRtn()">목록</button>

							<button type="button" class="btn btn-purple"
								onclick="fn_formDel()">삭제</button>

							<button type="button" class="btn btn-orange"
								onclick="fn_formSv()">저장</button>



						</div>




					</form>
					<script>
						function fn_formSv() {
							if (document.form1.title.value == '') {
								alert("해당 정보 입력 정확히 해주세요.");
								document.form1.title.focus();

							} else {
								document.form1.submit();
							}

						}
						function fn_formRtn() {
							document.formList.submit();

						}

						function fn_formDel() {
							if (confirm('홈페이지 전체에 영향을 줄수 있습니다.삭제하겠습니까?')) {

								document.form1.action = "slbannerDelete";
								document.form1.submit();

							} else {
							}

						}
					</script>

				</div>
		</section>
		</div>
		
	</section>
</section>


<form name="formList" action="slbannerList" method="post">
		<input type="hidden" name="searchType"
			value="<c:out value="${searchVO.searchType}"/>"> <input
			type="hidden" name="searchKeyword"
			value="<c:out value="${searchVO.searchKeyword}"/>"> <input
			type="hidden" name="orderKeyword"
			value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
			type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
	</form>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />




