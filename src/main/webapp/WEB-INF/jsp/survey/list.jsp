<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="surveyList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="srch"
		id="srch" value="SRCH" />

	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">시험지 목록: 관리자(superadmin 아이디) 시험
							데이타는 삭제 됩니다.</h2>
						
						
						
						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">시험/과제 종류</td>
								<td class="td_d"><select name="showset"
									style="width: 200px; height: 35px; padding: 5px; font-size: 15px">

										<option value=""
											<c:if test="${searchVO.showset eq ''}">selected</c:if>>전체</option>

										<option value="Y"
											<c:if test="${searchVO.showset eq 'Y'}">selected</c:if>>온라인 시험</option>
										<option value="N"
											<c:if test="${searchVO.showset eq 'N'}">selected</c:if>>재원생 과제</option>


								</select></td>



								<td class="td_h">시험명</td>
								<td class="td_d"><input type="text" name="testname"
									style="width: 95%" value="${searchVO.testname}"></td>

								



								<td class="td_d" rowspan="2"
									style="text-align: center; padding: 10px">
									
									
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
									
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button>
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
											<th style="width: 5%">#</th>
											<th style="width: 9%">분류</th>
											<th style="width: 10%">과제/시험</th>

											<th style="width: 10%">정답공개일</th>

											<th style="width: *">시험지명</th>
											<th style="width: 22%">부제목</th>



											<th style="width: 8%">실문항수</th>
											<th style="width: 15%">미리보기</th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="survey" items="${surveyList}"
											varStatus="status">



											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>


												<td>${survey.lectpname}</td>

												<td><c:if test="${survey.showset eq 'N'}">과제</c:if> <c:if
														test="${survey.showset eq 'Y'}">시험</c:if></td>

												<td>${survey.mdate}</td>



												<td><a href="surveyRead?idx=${survey.idx}">${survey.title}</a></td>
												<td>${survey.testname}</td>

												<c:if test='${survey.testicon eq "CBT"}'>

													<td>${survey.svcnt}</td>

													<td><c:if test='${survey.svcnt ne "0"}'>
															<a
																href='javascript:mpopupexam("mexamhj2?svyno=${survey.testcode}&idx=${survey.idx}")'>

																<i class="fa fa-tablet" aria-hidden="true"
																style="font-size: 28px; color: #ff3333"></i>
															</a>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<a
																href="javascript:tpopupexam('mexamhj3?svyno=${survey.testcode}&idx=${survey.idx}')">
																<i class="fa fa-mobile" aria-hidden="true"
																style="font-size: 28px"></i>
															</a>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<a
																href="javascript:popupexam('examhj2?svyno=${survey.testcode}&idx=${survey.idx}')">
																<i class="fa fa-desktop" aria-hidden="true"
																style="font-size: 20px; color: #3333ff"></i>
															</a>
														</c:if> <c:if test='${survey.svcnt eq "0"}'>-</c:if></td>
												</c:if>

												<c:if test='${survey.testicon eq "GBT"}'>

													<td>-</td>

													<td><a
														href="javascript:popupexam('/admin/gbl/egc/index.html')">
															<i class="fa fa-desktop" aria-hidden="true"
															style="font-size: 20px; color: #3333ff"></i>
													</a></td>
												</c:if>

												<c:if test='${survey.testicon eq "LAT"}'>

													<td>-</td>

													<td><a href="javascript:popupexam('/assessment2/')">
															<i class="fa fa-desktop" aria-hidden="true"
															style="font-size: 20px; color: #3333ff"></i>
													</a></td>
												</c:if>


												<c:if test='${survey.testicon eq "DBT"}'>

													<td>${survey.qcnt}</td>

													<td><a
														href="javascript:tpopupexam('teststart?userid=${sessionScope.USERID}&testcode=${survey.testcode}')">
															<i class="fa fa-tablet" aria-hidden="true"
															style="font-size: 28px; color: #ff3333"></i>
													</a></td>
												</c:if>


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
	function popupexam(_url) {
		window.open(_url,"POPEXAM1","left=0,top=0,toolbar=no,height=1200,width=1920,fullscreen=yes");
	}
</script>

<script>
	function tpopupexam(_url) {
		var _width = '990';
	    var _height = '730';
	    var _left = Math.ceil(( window.screen.width - _width )/3);
	    var _top = Math.ceil(( window.screen.height - _height )/3); 
		window.open(_url,"POPEXAM2","toolbar=no,scrollbars=no,left=" + _left + ",top="+ _top + ",height=" + _height + ",width=" + _width );
	}
</script>

<script>
	function mpopupexam(_url) {
	    var _height = '800';
	    var _width = '500';
	    var _left = Math.ceil(( window.screen.width - _width )/3);
	    var _top = Math.ceil(( window.screen.height - _height )/3); 
		window.open(_url,"MPOPEXAM3","toolbar=no,scrollbars=yes,left=" + _left + ",top="+ _top + ",height=" + _height + ",width=" + _width);
	}
	
	
</script>

<script>
	function fn_formSubmit() {
		document.form1.action = "surveyList";
		document.form1.submit();
	}
</script>

<script>
	function fn_formGo() {
		document.form1.action = "surveyForm";
		document.form1.submit();
	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
