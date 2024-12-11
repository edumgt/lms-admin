<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<form name="form1" action="courseSave" method="post"
	enctype="multipart/form-data">
	<input name="sn" type="hidden" value="${cvo.sn}">
	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">강좌 상세</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">


										<table id="customers">

											<tr>
												<td class="tdl" style="width: 15%">강좌코드(자동생성)</td>

												<td style="width: 35%; background-color: #eee; color: #111; font-weight:600">
												${cvo.leccode} 
												</td>

												<td class="tdl" style="width: 15%">등록일자</td>

												<td style="width: 35%">${cvo.wdate}</td>
											</tr>


											<tr>
												<td class="tdl" style="width: 15%">강좌명</td>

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
												</select>&nbsp;
												비노출은 재원생 용도 - 홈페이지 비노출
												</td>
											</tr>


											<tr>
												<td class="tdl" style="width: 15%">강좌분류</td>

												<td style="width: 35%"><select name="catcode"
													style="height: 30px; width: 99%">
														<option value="">::선택::</option>

														<c:forEach var="selctype" items="${selctype}"
															varStatus="status">
															<option value="${selctype.catcode}"
																<c:if test="${selctype.catcode eq cvo.info_value6}">selected</c:if>
																<c:if test="${selctype.catcode eq typecode}">selected</c:if>>${selctype.catname}</option>


														</c:forEach>
												</select></td>

												<td class="tdl" style="width: 15%">수강기간</td>
												<td style="width: 35%"><input name="term" type="text"
													value="${cvo.term}"
													style="width: 70px; height: 31px; padding: 2px; font-size: 14px"
													maxlength="3"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">일

												</td>
											</tr>



											<tr>


												<td class="tdl" style="width: 15%">강좌그룹</td>

												<td style="width: 88%" colspan="3"><input type="hidden"
													name="cknewsign"> <input type="hidden"
													name="ckbest"> <input type="hidden"
													name="ckpopular"> <input type="hidden"
													name="ckrecom"> <input type="hidden" name="cksale">
													<input type="hidden" name="ckexperi"> <input
													type="checkbox" name="best"
													<c:if test="${'on' eq cvo.best}">checked</c:if>>BEST&nbsp;&nbsp;

													<input type="checkbox" name="popular"
													<c:if test="${'on' eq cvo.popular}">checked</c:if>>인기&nbsp;&nbsp;
													<input type="checkbox" name="recom"
													<c:if test="${'on' eq cvo.recom}">checked</c:if>>추천&nbsp;&nbsp;


												</td>
											</tr>





											<tr>

												<td class="tdl" style="width: 15%">원가격</td>
												<td style="width: 35%"><input name="conprice"
													type="text" value="${cvo.conprice}"
													style="width: 140px; height: 31px; padding: 2px; font-size: 14px"
													maxlength="8"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">원

												</td>

												<td class="tdl" style="width: 15%">* 판매가격</td>

												<td style="width: 35%"><input name="sellprice"
													type="text" value="${cvo.sellprice}"
													style="width: 140px; height: 31px; padding: 2px; font-size: 14px"
													maxlength="8"
													onKeyup="this.value=this.value.replace(/[^0-9]/g,'');">원</td>
											</tr>

											<tr>

												<td class="tdl" style="width: 15%">강좌소개<br>(한글100자이내)
												</td>
												<td style="width: 85%" colspan="3"><textarea
														name="info_value5" cols="150" rows="2">${cvo.info_value5}</textarea>

												</td>
											</tr>

											<tr>



												<td class="tdl" style="width: 15%">연동 교재목록</td>

												<td style="width: 35%"><select name="prdcode"
													style="height: 30px; width: 99%">
														<option value="">::선택::</option>

														<c:forEach var="sbk" items="${sbk}" varStatus="status">
															<option value="${sbk.prdcode}"
																<c:if test="${cvo.prdcode eq sbk.prdcode}">selected</c:if>>${sbk.prdname}</option>
														</c:forEach>
												</select> <br>강좌의 교재 소개 부분 연동</td>


												<td class="tdl" style="width: 15%">강의방식</td>
												<td style="width: 35%"><input name="teacheridx"
													type="text" value="${cvo.teacheridx}" style="width: 100%">
												</td>


											</tr>



											<tr>


												<td class="tdl" style="width: 15%">* 배너 이미지 1<br>(500x400
													이상, jpg)
												</td>

												<td style="width: 35%"><input type="file"
													name="cosimg1file" /> <c:if
														test="${ !empty cvo.lecimg_r }">
														<img src="/admin/data/lecimg/${cvo.lecimg_r}"
															style="width: 100px">
													</c:if></td>


												<td class="tdl" style="width: 15%">배너 이미지 2<br>(500x400
													이상)
												</td>
												<td style="width: 35%"><input type="file"
													name="cosimg2file" /> <c:if
														test="${ !empty cvo.lecimg_l1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_l1}"
															style="width: 100px">
													</c:if></td>
											</tr>
											<tr>
												<td class="tdl" style="width: 15%">배너 이미지 3<br>(500x400
													이상)
												</td>

												<td style="width: 35%"><input type="file"
													name="cosimg3file" /> <c:if
														test="${ !empty cvo.lecimg_m1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_m1}"
															style="width: 100px">
													</c:if></td>
												<td class="tdl" style="width: 15%">배너 이미지 4<br>(500x400
													이상, jpg)
												</td>
												<td style="width: 35%"><input type="file"
													name="cosimg4file" /> <c:if
														test="${ !empty cvo.lecimg_s1 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_s1}"
															style="width: 100px">
													</c:if></td>
											</tr>

											<tr>


												<td class="tdl" style="width: 15%">* 강좌소개 빅배너<br>(800x1000
													이상)
												</td>

												<td style="width: 35%" colspan="3"><input type="file"
													name="cosimg5file" /> <c:if
														test="${ !empty cvo.lecimg_s5 }">
														<img src="/admin/data/lecimg/${cvo.lecimg_s5}"
															style="width: 500px">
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
</form>
<script>
	function fn_formDel() {
		document.form1.action = "csDelHj";
		document.form1.submit();
	}

	function fn_formSv() {
		var f = document.form1;
		
		if(f.best.checked){f.ckbest.value="on";}else{f.ckbest.value="off";}
		if(f.popular.checked){f.ckpopular.value="on";}else{f.ckpopular.value="off";}
		if(f.recom.checked){f.ckrecom.value="on";}else{f.ckrecom.value="off";}

		if (f.lecname.value == "") {
			alert('제목 등 중요 정보를 입력하세요.');
		} else {
			document.form1.submit();
		}

	}

	function fn_formRtn() {
		document.formList.submit();

	}
</script>


<form name="formList" action="courseList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />