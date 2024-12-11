<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="surveypoolList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="srch"
		id="srch" value="SRCH" /> <input type="hidden" name="idx" id="idx"
		value="" />

	
	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">시험지별 문항 목록</h2>
						<div class="actions panel_actions pull-right">
							<ul class="list-unstyled">
								<li
									style="float: left; display: inline-block; vertical-align: middle; padding-top: 10px">
									<select class="form-control" name="svyno" id="svyno"
									style="width: 600px">

										<option value="">::시험지 선택::</option>

										<c:forEach var="surveyList" items="${surveyList}"
											varStatus="status">

											<c:set var="key"
												value="${surveyList.testcode}_${surveyList.idx}" />

											<option value="${key}"
												<c:if test="${ searchVO.key eq key }">selected</c:if>>
												${surveyList.title} /
												${surveyList.testname}</option>

										</c:forEach>

								</select>&nbsp;&nbsp;
								</li>
								<li style="float: left;"></li>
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
											<th>#</th>

											<th>문항속성코드</th>
											<th>문항속성분류</th>
											<th>문항이미지</th>
											<th>정답</th>


										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out value="${status.index + 1}" /></td>

												<td>${listview.qtype}</td>
												<td>${listview.qtypename}</td>
												<td><a href="javascript:fn_formGo2('${listview.idx}')">${listview.title}</a></td>

												<td>${listview.answer}</td>


											</tr>
										</c:forEach>
									</tbody>
								</table>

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
	function fn_formGo2(_val) {
		document.form1.idx.value = _val;
		document.form1.action = "qstnRead";
		document.form1.submit();

	}
</script>

<script>
	function fn_formSubmit() {

		var examtype = $("#svyno option:checked").text();

		if (document.getElementById("svyno").value == "") {

			alert("시험지를 선택하세요");

		} else

		{
			if (examtype == "DBT") {

				document.form1.action = "surveypoolList";
				document.form1.submit();

			} else {

				document.form1.action = "khqslist2";
				document.form1.submit();

			}
		}
	}
</script>

<script>
	function fn_formGo() {

		if (document.getElementById("svyno").value == "") {

			alert("시험지를 선택하세요");

		} else

		{
			document.form1.action = "qstnForm";
			document.form1.submit();
		}
	}
</script>

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

