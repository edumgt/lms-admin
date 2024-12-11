<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">교재 상세</h2>
					<div class="actions panel_actions pull-right"></div>
				</header>
				<div class="content-body">
					<div class="row">
						<div class="col-md-12 col-sm-12 col-xs-12">
							<form name="form1" method="post" enctype="multipart/form-data">
								<input name="sn" type="hidden" value="${faqinfo.sn}"> <input
									name="prdcode" type="hidden" value="${faqinfo.prdcode}">

								<table id="customers">
									<tr>

										<td class="tdl" style="width: 15%">코드</td>

										<td style="width: 35%">${faqinfo.prdcode}</td>

										<td class="tdl" style="width: 15%">교재명</td>

										<td style="width: 35%"><input name="prdname" type="text"
											value="${faqinfo.prdname}" class="form-control"
											style="width: 100%"></td>

									</tr>

									<tr>

										<td class="tdl" style="width: 15%">판매가</td>

										<td style="width: 35%"><input name="sellprice"
											type="text" maxlength="8" value="${faqinfo.sellprice}"
											class="form-control" style="width: 70%"></td>



										<td class="tdl" style="width: 15%">원가</td>

										<td style="width: 35%"><input name="conprice" type="text"
											value="${faqinfo.conprice}"
											style="width: 70%; height: 30px; padding: 5px"> <input
											name="pirnt" type="text" value="Y"
											style="width: 25px; height: 30px; padding: 5px" maxlength="1"
											readonly>(PDF프린트)</td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">교재소개</td>

										<td style="width: 85%" colspan="3"><textarea
												name="info_value5" style="width: 100%; height: 180px">${faqinfo.info_value5}</textarea></td>

									</tr>

									<tr>

										<td class="tdl" style="width: 15%">노출여부</td>

										<td style="width: 35%"><select name="showset"
											style="height: 30px; width: 70px">
												<option value="">::선택::</option>


												<option value="Y"
													<c:if test="${faqinfo.showset eq 'Y'}">selected</c:if>>노출</option>
												<option value="N"
													<c:if test="${faqinfo.showset ne 'Y'}">selected</c:if>>비노출</option>

										</select>&nbsp;&nbsp;&nbsp; <select name="main_view"
											style="height: 30px; width: 120px">
												<option value="">::메인 노출 선택::</option>


												<option value="Y"
													<c:if test="${faqinfo.main_view eq 'Y'}">selected</c:if>>메인
													노출</option>
												<option value="N"
													<c:if test="${faqinfo.main_view ne 'Y'}">selected</c:if>>메인
													비노출</option>

										</select></td>



										<td class="tdl" style="width: 15%">분류</td>

										<td style="width: 35%"><select class="form-control"
											name="catcode" id="catcode" style="width: 250px">
												<option value="">::선택::</option>
												<c:forEach var="catlist" items="${catlist}"
													varStatus="status">
													<option value="${catlist.catcode}"
														<c:if test="${catlist.catcode eq faqinfo.catcode}">selected</c:if>>${catlist.catname}</option>
												</c:forEach>
										</select></td>

									</tr>



									<tr>


										<td class="tdl" style="width: 15%">페이지수</td>

										<td style="width: 35%"><input name="info_value1"
											type="text" value="${faqinfo.info_value1}"
											class="form-control" style="width: 100%"></td>

										<td class="tdl" style="width: 15%">주요내용</td>

										<td style="width: 35%"><input name="info_value2"
											type="text" value="${faqinfo.info_value2}"
											class="form-control" style="width: 100%"></td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">파일포맷</td>

										<td style="width: 35%"><input name="info_value3"
											type="text" value="${faqinfo.info_value3}"
											class="form-control" style="width: 100%"
											
											></td>

										<td class="tdl" style="width: 15%">-</td>

										<td style="width: 35%">-</td>

									</tr>


									<tr>


										<td class="tdl" style="width: 15%">* 소배너</td>

										<td style="width: 35%"><input type="file"
											name="cosimg1file" /> <c:if
												test="${ !empty faqinfo.prdimg_r }">
												<img src="/admin/data/prdimg/${faqinfo.prdimg_r}"
													style="width: 100px">
											</c:if> <br>jpg 포맷, 500 x 450 사이즈 추천</td>

										<td class="tdl" style="width: 15%">* PDF 파일</td>
										<td style="width: 35%"><input type="file"
											name="cosimg4file" /> <c:if
												test="${ !empty faqinfo.prdimg_s1 }">
												<a href="/admin/data/prdimg/${faqinfo.prdimg_s1}">${faqinfo.prdimg_s1}</a>
											</c:if> <br>다운로드용 pdf 필수 업로드</td>

									</tr>
									
									<tr>

										<td class="tdl" style="width: 15%">* 대배너</td>
										<td style="width: 85%" colspan="3"><input type="file"
											name="cosimg5file" /> <c:if
												test="${ !empty faqinfo.prdimg_s5 }">
												<img src="/admin/data/prdimg/${faqinfo.prdimg_s5}"
													style="width: 600px">
											</c:if>
											<br>상세 내용에 보여질 큰 이미지, jpg 600 x 800 이상 사이즈 추천
											</td>
									</tr>
									
									<tr>
										<td class="tdl" style="width: 15%">이미지 3</td>

										<td style="width: 35%"><input type="file"
											name="cosimg3file" /> <c:if
												test="${ !empty faqinfo.prdimg_m1 }">
												<img src="/admin/data/prdimg/${faqinfo.prdimg_m1}"
													style="width: 100px">
											</c:if></td>

										<td class="tdl" style="width: 15%">이미지 2</td>
										<td style="width: 35%"><input type="file"
											name="cosimg2file" /> <c:if
												test="${ !empty faqinfo.prdimg_l1 }">
												<img src="/admin/data/prdimg/${faqinfo.prdimg_l1}"
													style="width: 100px">
											</c:if></td>

									</tr>


									





								</table>


								<div class="form-group" style="margin-top: 10px">

									<button type="button" class="btn btn-gray"
										onclick="fn_formRtn()">목록</button>

									<button type="button" class="btn btn-purple"
										onclick="fn_formDel('${faqinfo.prdcode}')">삭제</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formSv()">저장</button>

								</div>

							</form>

						</div>


					</div>
				</div>
			</section>
		</div>

	</section>
</section>

<script>
	function fn_formSv() {

		if (document.form1.prdname.value == "") {
			alert("교재명을 입력하세요");

		} else {
			document.form1.action = "productSave";

			document.form1.submit();
		}

	}

	function fn_formRtn() {
		document.formList.submit();
	}

	function fn_formDel(_val) {

		document.form1.action = "bkDelete?prdcode=" + _val;
		document.form1.submit();
	}
</script>

<form name="formList" action="productList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />