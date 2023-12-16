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
					<h2 class="title pull-left">팝업등록</h2>

				</header>
				<div class="content-body">


					<form name="form1" action="hpbannerSave" method="post"
						enctype="multipart/form-data">

						<input type="hidden" name="sn" value="${hpbanner.sn}">


						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table id="customers">
									<tr>


										<td class="tdl" style="width: 15%">팝업제목</td>

										<td style="width: 35%"><input type="text"
											class="form-control" name="title" value="${hpbanner.title}"></td>


										<td class="tdl" style="width: 15%">팝업내용</td>
										<td style="width: 35%"><input name="info" type="text"
											class="form-control" value="${hpbanner.info}"></td>
									</tr>

									<tr>


										<td class="tdl" style="width: 15%">게시시작일</td>
										<td style="width: 35%"><input name="memo1" type="text"
											class="form-control datepicker" value="${hpbanner.memo1}"
											data-format="yyyy-mm-dd"></td>




										<td class="tdl" style="width: 15%">게시종료일</td>
										<td style="width: 35%"><input name="memo2" type="text"
											class="form-control datepicker" value="${hpbanner.memo2}"
											data-format="yyyy-mm-dd"></td>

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


							<button type="button" class="btn btn-info" data-toggle="modal"
								data-target="#myModal">팝업미리보기</button>
						</div>




					</form>
					<script>
						function fn_formSv() {
							if ( document.form1.title.value == '' ) {
								alert("해당 정보 입력 정확히 해주세요.");
								document.form1.title.focus();
								
							}else{document.form1.submit();}
							

						}
						function fn_formRtn() {
							document.formList.submit();

						}
						
						function fn_formDel() {
							document.form1.action = "hpbannerDelete";
							document.form1.submit();

						}
						
						
					</script>

				</div>
		</div>
		</div>
	</section>
	</div>


	<form name="formList" action="hpbannerList" method="post">
		<input type="hidden" name="searchType"
			value="<c:out value="${searchVO.searchType}"/>"> <input
			type="hidden" name="searchKeyword"
			value="<c:out value="${searchVO.searchKeyword}"/>"> <input
			type="hidden" name="orderKeyword"
			value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
			type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
	</form>




</section>
</section>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

<!-- General section box modal start -->
<div class="modal" id="myModal" tabindex="-1" role="dialog"
	aria-labelledby="ultraModal-Label" aria-hidden="true">
	<div class="modal-dialog modal-side modal-bottom-right">
		<div class="modal-content">
			<div class="modal-header" style="background-color: #eee">
				<h5 class="modal-title" style="font-weight: 700; text-align: left">[
					${hpbanner.title} ]</h5>
			</div>
			<div class="modal-body"
				style="font-weight: 700; text-align: center; height: 80px; padding-top: 20px">

				${hpbanner.info}</div>

			<div class="img-loader"
				style="text-align: center; height: 50px; width: 100%; padding-bottom: 10px">

			</div>

			<div class="modal-footer">
				<button data-dismiss="modal" class="btn btn-primary" type="button"
					id="modalCloseButton">닫기</button>
			</div>
		</div>
	</div>
</div>


