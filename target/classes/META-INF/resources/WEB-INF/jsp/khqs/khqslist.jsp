<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<!-- START CONTENT -->
<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<form id="form1" name="form1" method="post">
			<input type="hidden" name="orderKeyword" id="orderKeyword"
				value="<c:out value="${fn:trim(searchVO.orderKeyword)}" />" /> <input
				type="hidden" name="sn" id="sn" value="" />
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">문항 리스트</h2>
						<div class="pull-right" style="padding-top: 10px">
							<ul class="list-unstyled" style="width: 100%">

								<li style="float: left;"><select
									style="width: 220px; height: 30px; padding: 5px" name="qstype">
										<option value="">::문항종류 선택::</option>

										<option value="Q1"
											<c:if test="${ searchVO.qstype eq 'Q1' }">selected</c:if>>Q1: 단일선택</option>
											
										<option value="Q2"
											<c:if test="${ searchVO.qstype eq 'Q2' }">selected</c:if>>Q2: 단답형</option>
										
										<option value="Q3"
											<c:if test="${ searchVO.qstype eq 'Q3' }">selected</c:if>>Q3: 단답 유사답안</option>
										
										<option value="Q5"
											<c:if test="${ searchVO.qstype eq 'Q5' }">selected</c:if>>Q5: OX</option>
										<option value="Q6"
											<c:if test="${ searchVO.qstype eq 'Q6' }">selected</c:if>>Q6: 지문 선택</option>
										<option value="Q7"
											<c:if test="${ searchVO.qstype eq 'Q7' }">selected</c:if>>Q7: Drag 지문</option>
										<option value="Q8"
											<c:if test="${ searchVO.qstype eq 'Q8' }">selected</c:if>>Q8: Drag 문장</option>
											
										<option value="Q10"
											<c:if test="${ searchVO.qstype eq 'Q10' }">selected</c:if>>Q10: Click 지문</option>
										<option value="Q11"
											<c:if test="${ searchVO.qstype eq 'Q11' }">selected</c:if>>Q11: Click 문장</option>
											
								</select>&nbsp;&nbsp;</li>
								<li style="float: left;"><input type="text"
									style="width: 220px; height: 30px; padding: 5px"
									name="searchKeyword" value='${searchVO.searchKeyword}'
									placeholder="제목 또는 키워드"></li>
								<li style="float: left;">&nbsp;&nbsp;
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button> &nbsp;&nbsp;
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
											<th>#</th>
											<th style='width: 15%'>과목</th>
											<th style='width: *'>문항 제목</th>
											<th style='width: 12%'>타입</th>
											<th style='width: 12%'>분류</th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>
												<td>${listview.lecname}</td>
												<td><a href="javascript:fn_readGo('${listview.sn}')">${listview.title}</a></td>
												<td><c:out value="${listview.qstype}" /></td>
												<td><c:out value="${listview.qsri}" /></td>
											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
							<div class="col-md-12 col-sm-12 col-xs-12"
								style='border-top: 2px solid #d8d8d8; padding-top: 20px;'>
								<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
							</div>
						</div>
					</div>
				</section>
			</div>
		</form>
	</section>
</section>


<script>
	function fn_formSubmit() {
		document.form1.submit();
	}
</script>



<script>
	function fn_orderKey(_a) {
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>


<script>
	function fn_formGo() {
		location.href = "khqsform";
	}
</script>

<script>
	function fn_readGo(_a) {
		document.form1.sn.value = _a;
		document.form1.action = "khqsread";
		document.form1.submit();
	}
</script>

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />