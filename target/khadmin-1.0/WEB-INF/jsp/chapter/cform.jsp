<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<form name="form1"
	<c:if test="${cvo.idx eq '0'}">action="chapterSave"</c:if>
	<c:if test="${cvo.idx ne '0'}">action="chapterUp"</c:if> method="post"
	enctype="multipart/form-data">

	<input name="sn" type="hidden" value="${cvo.idx}"> <input
		name="idx" type="hidden" value="${cvo.idx}">

	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">강의/과제 상세</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">

										<table id="customers">

											<tr>
												<td class="tdl" style="width: 15%">강의/과제 타입</td>

												<td style="width: 85%" colspan="3"><select name="mtype"
													style="width: 200px; height: 35px; padding: 5px; 
													padding-bottom: 10px; font-size: 13px">
														<option value="URL"
															<c:if test="${cvo.mtype eq 'URL'}">selected</c:if>>동영상강의</option>

														<option value="WORK"
															<c:if test="${cvo.mtype eq 'WORK'}">selected</c:if>>과제</option>
												</select></td>
											</tr>

											<tr>
												<td class="tdl" style="width: 15%">타이틀</td>

												<td style="width: 35%"><input name="leccode"
													type="hidden" value="${cvo.leccode}"> <input
													name="title" type="text" value="${cvo.title}"
													class="form-control"> <input name="ord"
													type="hidden" value=""></td>

												<td class="tdl" style="width: 15%">URL</td>
												<td style="width: 35%"><input name="url" type="text"
													value="${cvo.url}" class="form-control"></td>

											</tr>

											<tr>

												<td class="tdl" style="width: 15%">RUNTIME(분)</td>
												<td style="width: 35%"><input name="time" type="text"
													value="${cvo.time}" class="form-control"
													style="width: 120px" maxlength="3"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>

												<td class="tdl" style="width: 15%">맛보기여부</td>

												<td style="width: 35%"><select name="sample"
													style="width: 200px; height: 35px; padding: 5px; font-size: 14px">
														<option value="N"
															<c:if test="${cvo.sample eq 'N'}">selected</c:if>>맛보기아님</option>

														<option value="Y"
															<c:if test="${cvo.sample eq 'Y'}">selected</c:if>>맛보기</option>
												</select></td>

											</tr>

											<tr>
												<td class="tdl" style="width: 15%">과제설명</td>
												<td style="width: 85%" colspan="3"><textarea
														name="html" id="html" style="width: 99%; height: 50px">${cvo.html}</textarea>
												</td>
											</tr>

											<tr>
												<td class="tdl" style="width: 15%">과제파일</td>
												<td style="width: 85%" colspan="3"><a
													href="/admin/data/lecimg/${cvo.upfile_name}">${cvo.upfile_name}</a>
													<input name="imgfile" type="file"></td>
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

		if (document.form1.title.value == "") {
			alert("제목 등 중요 정보를 입력하세요.");

		} else {
			document.form1.submit();
		}

	}

	function fn_formRtn() {
		document.formList.submit();

	}

	function fn_formDel() {
		document.form1.action = "chapterDelete";
		;
		document.form1.submit();
	}
</script>


<form name="formList" action="chapterList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">


	<input type="hidden" name="code2" value="${courseinfo.sn}">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />