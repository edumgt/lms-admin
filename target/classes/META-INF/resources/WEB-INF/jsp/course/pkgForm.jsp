<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" action="PackageSave" method="post"
	enctype="multipart/form-data">

	<input name="sn" type="hidden" value="${cvo.sn}">


	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">패키지 상세</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">


										<table id="customers">

											<tr>
												<td class="tdl" style="width: 15%">패키지코드</td>

												<td style="width: 35%">${cvo.leccode}</td>

												<td class="tdl" style="width: 15%">등록일자</td>

												<td style="width: 35%">${cvo.wdate}</td>
											</tr>


											<tr>
												<td class="tdl" style="width: 15%">패키지명</td>

												<td style="width: 35%"><input name="lecname"
													type="text" value="${cvo.lecname}" class="form-control"></td>

												<td class="tdl" style="width: 15%">노출(오픈)</td>

												<td style="width: 35%"><select name="info_use"
													style="height: 30px">
														<option value="">::선택::</option>
														<option value="Y"
															<c:if test="${cvo.info_use eq 'Y'}">selected</c:if>>오픈(노출)</option>
														<option value="N"
															<c:if test="${cvo.info_use eq 'N'}">selected</c:if>>비노출</option>
												</select></td>
											</tr>


											<tr>
												<td class="tdl" style="width: 15%">강좌분류</td>

												<td style="width: 35%"><select name="catcode"
													style="height: 30px;width:99%">
														<option value="">::선택::</option>

														<c:forEach var="selctype" items="${selctype}"
															varStatus="status">
															<option value="Y"
																<c:if test="${selctype.catcode eq cvo.catcode}">selected</c:if>>${selctype.catname}</option>


														</c:forEach>
												</select></td>

												<td class="tdl" style="width: 15%">강사선택</td>

												<td style="width: 35%"></td>
											</tr>



											<tr>


												<td class="tdl" style="width: 15%">강좌그룹</td>

												<td style="width: 85%" colspan="3"><input
													type="checkbox" name="new" value="Y"
													<c:if test="${'Y' eq cvo.newsign}">checked</c:if>>NEW&nbsp;&nbsp;
													<input type="checkbox" name="best" value="Y"
													<c:if test="${'Y' eq cvo.best}">checked</c:if>>BEST&nbsp;&nbsp;

													<input type="checkbox" name="popular" value="Y"
													<c:if test="${'Y' eq cvo.popular}">checked</c:if>>인기&nbsp;&nbsp;
													<input type="checkbox" name="recom" value="Y"
													<c:if test="${'Y' eq cvo.recom}">checked</c:if>>추천&nbsp;&nbsp;

													<input type="checkbox" name="sale" value="Y"
													<c:if test="${'Y' eq cvo.sale}">checked</c:if>>추천&nbsp;&nbsp;
													<input type="checkbox" name="experi" value="Y"
													<c:if test="${'Y' eq cvo.experi}">checked</c:if>>샘플강의&nbsp;&nbsp;
												</td>
											</tr>


											<tr>


												<td class="tdl" style="width: 15%">커리큘럼</td>

												<td style="width: 85%" colspan="3"></td>
											</tr>

											<tr>


												<td class="tdl" style="width: 15%">강좌소개</td>

												<td style="width: 85%" colspan="3">

													<textarea name="content"
														style="width: 100%;" cols="3">${cvo.content}</textarea>

												</td>
											</tr>




											<tr>

												<td class="tdl" style="width: 15%">수강기간</td>
												<td style="width: 35%"><input name="term" type="text"
													value="${cvo.term}"
													style="width: 70px; height: 31px; padding: 2px; padding-bottom: 10px; font-size: 13px"
													maxlength="3"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">일

												</td>

												<td class="tdl" style="width: 15%">할인율</td>

												<td style="width: 35%"></td>
											</tr>

											<tr>

												<td class="tdl" style="width: 15%">원가격</td>
												<td style="width: 35%"><input name="conprice"
													type="text" value="${cvo.conprice}"
													style="width: 140px; height: 31px; padding: 2px; padding-bottom: 10px; font-size: 13px"
													maxlength="5"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">원

												</td>

												<td class="tdl" style="width: 15%">판매가격</td>

												<td style="width: 35%"><input name="sellprice"
													type="text" value="${cvo.sellprice}"
													style="width: 140px; height: 31px; padding: 2px; padding-bottom: 10px; font-size: 13px"
													maxlength="5"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">원</td>
											</tr>
											
											<tr>

												<td class="tdl" style="width: 15%">강좌목록</td>
												<td style="width: 35%">등록강좌수 : <a href="PackCosList?code2=${cvo.leccode}">${cvo.mcnt}개 관리로 이동</a>

												</td>

												<td class="tdl" style="width: 15%">교재목록</td>

												<td style="width: 35%"></td>
											</tr>







											<tr>


												<td class="tdl" style="width: 15%">이미지 1</td>

												<td style="width: 35%"><input type="file"
													name="cosimg1file" /> <c:if
														test="${ !empty cvo.lecimg_r }">
														<img src="/admin/data/lecimg/${cvo.lecimg_r}"
															style="width: 100px">
													</c:if></td>


												<td class="tdl" style="width: 15%">이미지 2</td>
												<td style="width: 35%"><input type="file"
													name="cosimg2file" /> <c:if
														test="${ !empty cvo.lecimg_l1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_l1}"
															style="width: 100px">
													</c:if></td>
											</tr>
											<tr>
												<td class="tdl" style="width: 15%">이미지 3</td>

												<td style="width: 35%"><input type="file"
													name="cosimg3file" /> <c:if
														test="${ !empty cvo.lecimg_m1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_m1}"
															style="width: 100px">
													</c:if></td>
												<td class="tdl" style="width: 15%">이미지 4</td>
												<td style="width: 35%"><input type="file"
													name="cosimg4file" /> <c:if
														test="${ !empty cvo.lecimg_s1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_s1}"
															style="width: 100px">
													</c:if></td>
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
	function fn_formDel() {

	}

	function fn_formSv() {

	}

	function fn_formRtn() {
		document.formList.submit();

	}
</script>


<form name="formList" action="PackageList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />