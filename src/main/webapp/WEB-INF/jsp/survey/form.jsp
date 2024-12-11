<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<form name="form1" action="testInsert" method="post"
	enctype="multipart/form-data">

	<input type="hidden" id="showset" name="showset" value="Y">

	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">시험지 신규</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table id="customers">
									<tr>
										<td class="tdl" style="width: 15%">시험지명</td>
										<td style="width: 35%"><input name="testname"
											value="${survey.testname}" type="text" class="form-control"
											required></td>
										<td class="tdl" style="width: 15%">서브 타이틀</td>
										<td style="width: 35%"><input name="title"
											value="${survey.title}" type="text" class="form-control"
											required></td>
									</tr>
									<tr>

										<td class="tdl" style="width: 15%">실판매가</td>
										<td style="width: 35%"><input name="sellprice"
											value="${survey.sellprice}" type="text" class="form-control"
											required
											oninput="this.value = this.value.replace(/[^0-9.]/g, '').replace(/(\..*)\./g, '$1');"
											></td>

										<td class="tdl" style="width: 15%">노출판매가</td>

										<td style="width: 35%"><input name="conprice" type="text"
											class="form-control" value="${survey.conprice}"
											style="width: 100%"
											oninput="this.value = this.value.replace(/[^0-9.]/g, '').replace(/(\..*)\./g, '$1');"
											></td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">문항수</td>
										<td style="width: 35%"><input name="question"
											value="${survey.question}" type="text" class="form-control"
											required></td>
										<td class="tdl" style="width: 15%">제한시간(분)</td>
										<td style="width: 35%"><input name="time"
											value="${survey.time}" type="text" class="form-control"
											required></td>

									</tr>
									<tr>
										<td class="tdl" style="width: 15%">분류</td>
										<td style="width: 35%"><select class="form-control"
											required name="searchkey" id="searchkey" style="width: 250px">
												<option value="">::선택::</option>
												<c:forEach var="code2List" items="${usercodeList}"
													varStatus="status">
													<option value="${code2List.code}"
														<c:if test="${code2List.code eq survey.searchkey}">selected</c:if>>${code2List.codename}</option>
												</c:forEach>
										</select></td>
										<td class="tdl" style="width: 15%">시험종류</td>
										<td style="width: 35%"><select class="form-control"
											required name="testicon" id="testicon" style="width: 250px">
												

												<option value="DBT"
													selected>DBT</option>

												<!-- 
												<option value="CBT"
													<c:if test="${'CBT' eq survey.testicon}">selected</c:if>>CBT</option>
												<option value="LAT"
													<c:if test="${'LAT' eq survey.testicon}">selected</c:if>>LAT</option>
												<option value="GBT"
													<c:if test="${'GBT' eq survey.testicon}">selected</c:if>>GBT</option>
												-->


										</select></td>

									</tr>

									<tr>
										<td class="tdl" style="width: 15%">강좌선택</td>
										<td style="width: 85%" colspan="3"><select name="prior"
											id="prior" onchange="chgprior(this)"
											style="width: 350px; padding: 5px; height: 30px">
												<option value="">::선택::</option>
												<c:forEach var="courseList" items="${courseList}"
													varStatus="status">
													<option
														<c:if test="${courseList.leccode eq survey.prior}">selected</c:if>
														value=<c:out value="${courseList.leccode}"/>><c:out
															value="${courseList.lecname}" /></option>
												</c:forEach>
										</select>&nbsp;&nbsp;<input type="number"
											style="height: 30px; width: 80px" min='1' max='30' step='1'
											id="ordercnt" name="ordercnt">강의 이후(숫자만 입력 가능)</td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">주의사항</td>

										<td style="width: 35%"><textarea name="content"
												class="form-control" style="width: 100%">${survey.content}</textarea></td>


										<td class="tdl" style="width: 15%">정답노출일정</td>

										<td style="width: 35%"><input type="number" maxlength="8"
											style="height: 30px; width: 120px" id="mdate" name="mdate"
											value="${survey.mdate}" required>(YYYYMMDD:년도월일)</td>
									</tr>

									<tr>

										<td class="tdl" style="width: 15%">소배너</td>
										<td style="width: 35%"><input type="file"
											name="cosimg1file" /></td>
										<td class="tdl" style="width: 15%">대배너</td>
										<td style="width: 35%"><input type="file"
											name="cosimg2file" /></td>

									</tr>


								</table>

							</div>

						</div>
						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray"
								onclick="confirmToList()">목록</button>

							<input type="button" class="btn btn-orange" value="저장"
								onclick="fn_formSv()">
						</div>

					</div>
				</section>
			</div>

		</section>
	</section>

</form>
<script>
function chgprior(_this){
if ( _this.value == ""){
document.getElementById("showset").value = "Y";
//console.log(document.getElementById("showset").value);
}else{
document.getElementById("showset").value = "N";
//console.log(document.getElementById("showset").value);
}
}
</script>
<script>

	function fn_formSv() {
		if (document.getElementById("prior").value != "") {
			document.getElementById("showset").value = "N";
		} else {
			document.getElementById("showset").value = "Y";
		}

		if (document.form1.testname.value == "") {

			alert("시험 제목을 입력하세요.");
		} else {

			if (document.form1.title.value == "") {

				alert("시험 서브 타이틀을 입력하세요.");
			} else {

				if (document.form1.sellprice.value == "") {

					alert("판매가를 입력하세요.");
				} else {

					if (document.form1.time.value == "") {

						alert("제한 시간을 입력하세요.");
					} else {

						if (document.form1.mdate.value == "") {

							alert("정답 공개일자를 입력하세요.");
						} else {
							document.form1.action = "testInsert";
							document.form1.submit();

						}
					}
				}

			}
		}

	}
	function confirmToList() {
		location.href = "surveyList";
	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


