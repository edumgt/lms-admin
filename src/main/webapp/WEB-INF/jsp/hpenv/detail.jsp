<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<script>
function warning(){
	
	alert("${warn}");
}
<c:if test='${ warn ne "-" }'>
warning();
</c:if>

</script>

<form name="form1" action="hpenvSave" method="post"
	enctype="multipart/form-data">

	<input name="sn" type="hidden" value="${cvo.sn}">


	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">대분류 입력</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">


										<table id="customers">

											<tr>
												<td class="tdl" style="width: 15%">노출대상</td>

												<td style="width: 35%"><select name="etcgoid"
													style="width: 200px; height: 35px; padding: 5px; padding-bottom: 10px; font-size: 13px">
														<option value="">::선택::</option>
														<c:forEach var="seletc" items="${seletc}"
															varStatus="status">
															<option value="${seletc.sn}"
																<c:if test="${cvo.etcgoid eq seletc.sn}">selected</c:if>>${seletc.elsname}</option>
														</c:forEach>

												</select></td>


												<td class="tdl" style="width: 15%">노출타입</td>
												<td style="width: 35%">

<input type="radio" name="cspk" value="1" <c:if test="${empty cvo.cspk or cvo.cspk eq '1'}">checked</c:if>>&nbsp;과정(강좌) 라인&nbsp;&nbsp; 
<input type="radio" name="cspk" value="2" <c:if test="${cvo.cspk eq '2'}">checked</c:if>>&nbsp;패키지 라인&nbsp;&nbsp;

</td>



											</tr>


											<tr>
												<td class="tdl" style="width: 15%">타이틀</td>

												<td style="width: 35%"><input name="title" type="text"
													value="${cvo.title}" class="form-control"></td>


												<td class="tdl" style="width: 15%">순서</td>
												<td style="width: 35%"><input name="ord" type="text"
													value="${cvo.ord}" class="form-control"
													style="width: 120px" maxlength="2"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>



											</tr>

											<tr>
												<td class="tdl" style="width: 15%">태그</td>

												<td style="width: 35%"><input name="cmstag" type="text"
													value="${cvo.cmstag}" class="form-control"></td>


												<td class="tdl" style="width: 15%">노출타입</td>

												<td style="width: 35%"><select id="cmstype"
													style="width: 300px; padding-left: 10px; padding-right: 20px"
													name="cmstype" class="form-control m-bot15">
														<option value="">::노출타입 선택::</option>
														<c:forEach var="selcc" items="${selcc}" varStatus="status">
															<option
																<c:if test="${cvo.cmstype eq selcc.tgcode}">selected</c:if>
																value=<c:out value="${selcc.tgcode}"/>><c:out
																	value="${selcc.tgname}" /></option>
														</c:forEach>
												</select></td>



											</tr>




										</table>


										<div class="form-group" style="margin-top: 10px">

											<button type="button" class="btn btn-gray"
												onclick="fn_formRtn()">목록</button>

											<button type="button" class="btn btn-purple"
												onclick="fn_formDel()">삭제</button>

											<button type="button" class="btn btn-orange"
												onclick="fn_formSv()">저장</button>


										</div>

									</div>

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
		document.form1.action = "hpenvSave";
		document.form1.submit();

	}

	function fn_formDel() {
		if (confirm("과정정보에 영향 없이 메인 노출의 라인 하나만 안보이게 됩니다.삭제하시겠습니까?")) {
			document.form1.action = "hpenvDelete";
			document.form1.submit();
		}

	}

	function fn_formRtn() {
		document.formList.submit();

	}
</script>


<form name="formList" action="hpenvList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
