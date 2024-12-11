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
				<section class="box bg-white" style="padding: 10px">
					<input type="hidden" name="tsn" id="tsn" value="${khtestvo.sn}" />
					시험명칭: ${khtestvo.testname} / 시험코드:
					${khtestvo.testcode} / 과목(코드):
					${khtestvo.lectpname}(${khtestvo.searchkey}) / 배치순서: 0 이면 제외, 1 이상
					순번 지정, 순서값이 동일할 경우 경고 합니다.
				</section>
			</div>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">문항 리스트</h2>
						<div class="pull-right" style="padding-top: 10px">
							<ul class="list-unstyled" style="width: 100%">

								<li style="float: left;">&nbsp;&nbsp;
									
									<input type="text" value="${qname}" name="qname"
									style="width:200px"
									>
									
									<input type="hidden"
									value="${khtestvo.testcode}"
									name="testcode">
									
									<input type="hidden"
									value="${khtestvo.searchkey}"
									name="searchkey">
									
									<input type="hidden"
									value="${svyno}"
									name="svyno">
									
									<button type="submit" class="btn btn-success "
										>검색</button>
									
									<button type="button" class="btn btn-warning "
										onclick="javascript:location.reload()">새로고침</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button> &nbsp;&nbsp;
								</li>
							</ul>
						</div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table" style="font-size:13px">
									<thead>
										<tr>
											<th>#</th>
											<th style='width: 15%'>과목분류</th>
											<th style='width: *'>문항 제목</th>
											<th style='width: 7%'>타입</th>
											<th style='width: 15%'>배치순서</th>
										</tr>
									</thead>
									<tbody>

										<c:forEach var="listview" items="${listview}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>
												<td style="font-weight: 600; color: #000">${listview.lecname}</td>
												<td>${listview.title}</td>
												<td>${listview.qstype}</td>

												<td><select
													style="height: 27px; padding: 3px; color: #000"
													name="fruit" id="tordsel${listview.sn}"
													onchange="javascript:call_tord('${listview.sn}','tordsel${listview.sn}')">
														<c:forEach var="cnt" begin="0" end="100">
															<option value="${cnt}"
																<c:if test="${cnt eq listview.tord}">selected</c:if>>${cnt}</option>
														</c:forEach>
												</select>&nbsp;<input type="button"
												onclick="call_tordbtn('${listview.sn}','tordsel${listview.sn}')" value="제외" class="btn">
												
												</td>

											</tr>


										</c:forEach>
									</tbody>
								</table>
							</div>

						</div>
					</div>
				</section>
			</div>
		</form>
	</section>
</section>


<script>
	function checkDupl() {
		var temp = [];
		var obj = $('select[name="fruit"]');
		var result = false;

		$(obj).each(function(i) {
			temp[i] = $(this).val();
		});

		$(temp).each(function(i) {
			var x = 0;

			$(obj).each(function() {

				if (temp[i] == $(this).val() && temp[i] != "0") {
					x++;
				}

			});

			if (x > 1) {

				alert('동일한 순서 값이 있습니다.');
				result = true;
				return false;
			}

		});

		return result;
	}
</script>

<form name="form2" method="post">
	<input type="hidden" name="tord"> <input type="hidden"
		name="tsn"> <input type="hidden" name="qsn">
</form>

<script>
	
	function call_tord(_a, _b) {
		var tord = $("#" + _b + " option:checked").val();
		document.form2.qsn.value = _a;
		document.form2.tsn.value = $("#tsn").val();
		document.form2.tord.value = tord;

		document.form2.target = "_hid_edumgt_";
		document.form2.action = "khtestqstnorder";
		document.form2.submit();

	}

	function call_tordbtn(_a, _b) {
		var tord = $("#" + _b + " option:checked").val();
		document.form2.qsn.value = _a;
		document.form2.tsn.value = $("#tsn").val();
		document.form2.tord.value = "0";

		document.form2.target = "_hid_edumgt_";
		document.form2.action = "khtestqstnorder";
		document.form2.submit();

	}
</script>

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