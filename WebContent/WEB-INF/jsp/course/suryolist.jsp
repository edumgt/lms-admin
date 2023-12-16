<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<!-- START CONTENT -->
<form id="form1" name="form1" method="post" action="SuryoList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="sn"
		id="sn" value="" /> <input type="hidden" name="srch" id="srch"
		value="SRCH" />
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">수료자 목록</h2>



						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">과정선택</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 300px; padding: 10px" name="code2">
										<option value="">::과정 선택::</option>
										<c:forEach var="courseList" items="${courseList}"
											varStatus="status">
											<option
												<c:if test="${courseList.cosn eq searchVO.code2}">selected</c:if>
												value=<c:out value="${courseList.cosn}"/>><c:out
													value="${courseList.cotitle}" /></option>
										</c:forEach>
								</select></td>

								<td class="td_h">수강생명</td>
								<td class="td_d"><input type="text" name="username"
									style="width: 95%" value="${searchVO.username}"></td>




								<td class="td_h">수강생아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>

								<td class="td_h">강사명</td>
								<td class="td_d"><input type="text" name="ttname"
									style="width: 95%" value="${searchVO.ttname}"></td>
							</tr>

							<tr>


								<td class="td_h">수료여부</td>
								<td class="td_d"><select id="suryo"
									style="width: 300px; padding: 10px" name="suryo">
										<option value="">::선택::</option>

										<option <c:if test="${'N' eq searchVO.suryo}">selected</c:if>
											value="N">미수료</option>
										<option <c:if test="${'Y' eq searchVO.suryo}">selected</c:if>
											value="Y">수료</option>

								</select></td>

								<td class="td_h">-</td>
								<td class="td_d">-</td>

								<td class="td_h">-</td>
								<td class="td_d">-</td>


								<td class="td_d">-</td>
								<td class="td_d">
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">수료처리</button>
								</td>
							</tr>
						</table>




					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th>#</th>

											<th>수강생</th>
											<th>강좌명</th>

											<th>강사명</th>


											<th>처리일자</th>

											<th>수료증번호</th>

											<th>수료증인쇄</th>



										</tr>
									</thead>
									<tbody>
										<c:forEach var="courseserList" items="${courseserList}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>

												<td><a
													href="javascript:popupuser('studentRead2?uid=${courseserList.userid}')">${courseserList.username}
														( ${courseserList.userid} )</a></td>

												<td>${courseserList.title}</td>

												<td>${courseserList.ttname}</td>




												<td><c:if test="${'N' eq courseserList.suryo}">-</c:if>
													<c:if test="${'Y' eq courseserList.suryo}">${courseserList.suryodate}</c:if></td>

												<td><c:if test="${'N' eq courseserList.suryo}">-</c:if>

													<c:if test="${'Y' eq courseserList.suryo}">${courseserList.suryocode}</c:if>
												</td>

												<td><c:if test="${'N' eq courseserList.suryo}">미수료</c:if>

													<c:if test="${'Y' eq courseserList.suryo}">
														<input type="button" value="수료증보기"
															onclick="javascript:popupuser2('SuryoRead?uid=${courseserList.userid}')"
															class="btn btn-purple">
													</c:if></td>



											</tr>




										</c:forEach>
									</tbody>
								</table>
							</div>
							<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
						</div>
					</div>
				</section>
			</div>
		</section>
	</section>
</form>



<script>
	function fn_formSubmit() {
		document.form1.action = "SuryoList";
		document.form1.submit();
	}
	
	function fn_formGo() {
		document.form1.action = "SuryoForm";
		document.form1.submit();
	}

	
	
</script>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


