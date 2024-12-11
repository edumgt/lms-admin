<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<!-- START CONTENT -->
<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

		<form id="form1" name="form1" method="post" action="hpenv2List">
			<input type="hidden" name="orderKeyword" id="orderKeyword"
				value="<c:out value="${fn:trim(searchVO.orderKeyword)}" />" /> <input
				type="hidden" name="id" id="id" value="" /> <input type="hidden"
				name="lcode" id="lcode" value="" />

			<div class="col-lg-12">
				<section class="box ">

					<header class="panel_header">
						<h2 class="title pull-left">CMS 노출 목록</h2>
						<div class="pull-right" style="padding-top: 10px">
							<ul class="list-unstyled" style="width: 100%">

								<li style="float: left;"><select id="selectlcode"
									style="width: 300px; padding-left: 10px; padding-right: 20px"
									name="code2" class="form-control m-bot15">
										<option value="0">::노출 타이틀 선택::</option>
										<c:forEach var="courseList" items="${courseList}"
											varStatus="status">
											<option
												<c:if test="${courseList.sn eq searchVO.code2}">selected</c:if>
												value="${courseList.sn}">
												
												<c:if test="${courseList.cspk eq '1'}">[과정] </c:if>
												<c:if test="${courseList.cspk eq '2'}">[패키지] </c:if>
												${courseList.title}
												
												
												</option>
										</c:forEach>
								</select></li>
								<li style="float: left;">&nbsp;&nbsp;
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button>
								</li>
							</ul>
						</div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th style="width: 5%">#</th>


											<th style="width: *">연동 과정 또는 패키지명</th>
											<th style="width: 15%">순서 숫자 조정</th>

											<th style="width: 10%">삭제</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>


												<td>${listview.title}</td>

												<td>${listview.ord}&nbsp;&nbsp;<a
													href="javascript:fn_orderUp('${listview.sn}','${listview.ord}')"><span
														title="연번과 무관하게 숫자상의 차이만 있으면 됩니다.">▲</span></a> <a
													href="javascript:fn_orderDown('${listview.sn}','${listview.ord}')"><span
														title="연번과 무관하게 숫자상의 차이만 있으면 됩니다.">▼</span></a>

												</td>
												<td><input type="button" value="삭제"
													onclick="deletePkgCos('${listview.sn}')"
													class="btn btn-purple"></td>

											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
							<div class="col-md-12 col-sm-12 col-xs-12"
								style='border-top: 2px solid #d8d8d8; padding-top: 20px;'>
								<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
							</div>
		</form>

		<form name="form2">
			<input type="hidden" name="sn"> <input type="hidden"
				name="code2" value="${searchVO.code2}"> <input type="hidden"
				name="ord">
		</form>


		<script>
			function fn_formSubmit() {
				document.form1.action = "hpenv2List";
				if (document.form1.code2.value == "0") {
					alert("과목코드를 선택하세요");
					
				} else {
					document.form1.submit();
				}
			}

			function fn_formGo() {
				
				document.form1.action = "hpenv2Form";
				
				
				if (document.form1.code2.value == "0") {
					alert("과목코드를 선택하세요");
					
				} else {
					document.form1.submit();
				}

			}

			function deletePkgCos(_param) {

				if (confirm("홈페이지 노출 해당 라인에서만 삭제 됩니다.")) {

					document.form2.sn.value = _param;

					document.form2.action = "hpenv2Del";
					document.form2.target = "_hid_edumgt_";
					document.form2.submit();

				}
			}

			function fn_orderUp(_sn, _ord) {

				document.form2.sn.value = _sn;
				document.form2.ord.value = _ord;

				document.form2.action = "hpenv2Up";
				document.form2.target = "_hid_edumgt_";
				document.form2.submit();
			}

			function fn_orderDown(_sn, _ord) {

				document.form2.sn.value = _sn;
				document.form2.ord.value = _ord;

				document.form2.action = "hpenv2Down";
				document.form2.target = "_hid_edumgt_";
				document.form2.submit();
			}
		</script>


		</div>
		</div>
	</section>
	</div>
</section>
</section>
<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
