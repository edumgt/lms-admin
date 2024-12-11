<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>


<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" action="tutorSave" method="post"
	enctype="multipart/form-data">

	<input name="sn" type="hidden" value="${cvo.sn}"> <input
		name="usertypecode" type="hidden" value="TT">


	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">강사 상세 정보</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">


										<table id="customers">



											<tr>

												<td class="tdl" style="width: 15%">강사명</td>
												<td style="width: 35%"><input name="username"
													type="text" value="${cvo.username}" class="form-control"
													style="width: 180px"></td>

												<td class="tdl" style="width: 15%">연락처</td>

												<td style="width: 35%"><input name="mobile" type="text"
													value="${cvo.mobile}" class="form-control"
													style="width: 180px" maxlength="11"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>
											</tr>
											<tr>

												<td class="tdl" style="width: 15%">아이디</td>
												<td style="width: 35%"><input name="userid" type="text"
													value="${cvo.userid}" class="form-control"
													style="width: 180px"
													<c:if test="${ !empty cvo.userid }">readonly</c:if>></td>

												<td class="tdl" style="width: 15%">비번</td>

												<td style="width: 35%">
												<c:if test="${ !empty cvo.userid }">
												-
												</c:if>
												
												<c:if test="${ empty cvo.userid }">
												<input name="userpw" type="text"
													value="" class="form-control"
													style="width: 100%">
												</c:if>
													
													</td>

											</tr>

											<tr>

												<td class="tdl" style="width: 15%">이메일</td>
												<td style="width: 35%"><input name="email" type="text"
													value="${cvo.email}" class="form-control"
													style="width: 180px"></td>

												<td class="tdl" style="width: 15%">생년월일(YYYYMMDD)</td>

												<td style="width: 35%"><input name="birthyyyymmdd"
													type="text" value="${cvo.birthyyyymmdd}"
													class="form-control" style="width: 180px" maxlength="8"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>

											</tr>


										</table>

										<div
											style="padding: 5px; margin-top: 15px; margin-bottom: 5px; width: 200px; text-align: left; font-size: 15px;">+
											운영강좌 내역</div>

										<table id="customers">


											<tr>

												<td class="tdl" style="width: 25%">분야</td>
												<td class="tdl" style="width: 25%">과정명</td>
												<td class="tdl" style="width: 25%">수강료</td>
												<td class="tdl" style="width: 25%">수강인원</td>


											</tr>


											<c:set var="leccnt" value="0" />
											<c:forEach var="listview" items="${listview}"
												varStatus="status">
												<c:set var="leccnt" value="${leccnt + 1}" />

												<tr>

													<td style="width: 25%; text-align: center">${listview.typecode}</td>
													<td style="width: 25%; text-align: center">${listview.title}</td>
													<td style="width: 25%; text-align: right"><fmt:formatNumber
															value="${listview.price}" pattern="#,###" />원</td>
													<td style="width: 25%; text-align: right">
												
												<c:if test="${ not empty listview.stcnt }">
												${listview.stcnt}
												</c:if> 
												
												<c:if test="${ empty listview.stcnt }">
												0
												</c:if> &nbsp;명
												
												</td>


												</tr>



											</c:forEach>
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

		if (document.form1.username.value == '') {
			alert('이름을 입력하세요');
			document.form1.username.focus();
		} else {

			if (document.form1.mobile.value == '') {
				alert('mobile 입력하세요');
				document.form1.mobile.focus();
			} else {
				if (document.form1.userid.value == '') {
					alert('아이디를 입력하세요');
					document.form1.userid.focus();
				} else {
					

						document.form1.action = "tutorSave";

						document.form1.submit();

					
				}
			}

		}

	}

	function fn_formRtn() {
		document.formList.submit();

	}

	function fn_formDel() {

		<c:if test='${ leccnt > 0 }'>

		alert("운영 강좌 정보가 있어서 삭제가 불가능 합니다.");

		</c:if>

		<c:if test='${ leccnt < 1 }'>

		if (confirm("강사 정보 삭제시 시스템에 영향을 줄수 있습니다.삭제하시겠습니까?")) {

			document.form1.action = "tutorDelete";
			document.form1.submit();

		}

		</c:if>

	}
</script>


<form name="formList" action="tutorList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />