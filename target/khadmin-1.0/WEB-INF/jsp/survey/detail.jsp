<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<form name="form1" action="surveySave" method="post"
	enctype="multipart/form-data">
	<input type="hidden" name="sn" value="${survey.sn}"> <input
		type="hidden" name="testcode" value="${survey.testcode}">
		
		<input type="hidden" id="showset" name="showset" value="${ survey.showset}">
	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">시험지 상세</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table id="customers">
									<tr>
										<td class="tdl" style="width: 15%">시험제목</td>
										<td style="width: 85%" colspan="3"><input name="testname"
											value="${survey.testname}" type="text" class="form-control"
											required></td>

									</tr>
									<tr>
										<td class="tdl" style="width: 15%">서브</td>
										<td style="width: 35%"><input name="title" type="text"
											class="form-control" value="${survey.title}"
											style="width: 100%"></td>
										<td class="tdl" style="width: 15%">테스트코드</td>
										<td style="width: 35%">${survey.testcode}</td>
									</tr>
									<tr>


										<td class="tdl" style="width: 15%">실판매가</td>

										<td style="width: 35%"><input name="sellprice"
											type="text" class="form-control" value="${survey.sellprice}"
											style="width: 100%"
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

										<td style="width: 35%"><input name="question" type="text"
											class="form-control" value="${survey.question}"
											style="width: 100%"></td>

										<td class="tdl" style="width: 15%">시험시간(분)</td>

										<td style="width: 35%"><input name="time" type="text"
											class="form-control" value="${survey.time}"
											style="width: 100%"></td>


									</tr>

									<tr>
										<td class="tdl" style="width: 15%">분류</td>
										<td style="width: 35%"><select 
										
										class="form-control"
											name="searchkey" id="searchkey" style="width: 250px">
												<option value="">::선택::</option>
												<c:forEach var="code2List" items="${usercodeList}"
													varStatus="status">
													<option value="${code2List.code}"
														<c:if test="${code2List.code eq survey.searchkey}">selected</c:if>>${code2List.codename}</option>
												</c:forEach>
										</select></td>
										<td class="tdl" style="width: 15%">시험종류</td>
										<td style="width: 35%"><select class="form-control"
											name="testicon" id="testicon" style="width: 250px">
												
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
										<td class="tdl" style="width: 15%">강좌선택(미 선택시 제외)</td>
										<td style="width: 85%" colspan="3"><select name="prior"
											id="prior" 
											onchange="chgprior(this)"
											style="width: 380px; padding: 5px; height: 30px">
												<option value="">::선택::</option>
												<c:forEach var="courseList" items="${courseList}"
													varStatus="status">
													<option
														<c:if test="${courseList.leccode eq survey.prior}">selected</c:if>
														value=<c:out value="${courseList.leccode}"/>><c:out
															value="${courseList.lecname}" /></option>
												</c:forEach>
										</select>&nbsp;&nbsp;<input type="number"
											style="height: 30px; width: 80px" min='0' max='30' step='1'
											id="ordercnt" name="ordercnt" value="${survey.ordercnt}">&nbsp;강의/과제
											이후(숫자만 입력 가능) - 강좌 연결 없으면 온라인 노출</td>

									</tr>
									
									

									<tr>


										<td class="tdl" style="width: 15%">주의사항</td>

										<td style="width: 35%"><textarea
												name="content" class="form-control" style="width: 100%">${survey.content}</textarea></td>
										
										
										<td class="tdl" style="width: 15%">정답노출일정</td>

										<td style="width: 35%" >
										<input type="number" maxlength="8"
											style="height: 30px; width: 120px" 
											id="mdate" name="mdate" value="${survey.mdate}">(YYYYMMDD:년도월일)
										</td>




									</tr>

									<tr>

										<td class="tdl" style="width: 15%">소배너</td>
										<td style="width: 35%"><input type="file"
											name="cosimg1file" /> <c:if
												test="${ !empty survey.testimg_r }">
												<img src="/admin/data/prdimg/${survey.testimg_r}"
													style="width: 100px">
											</c:if></td>
										<td class="tdl" style="width: 15%">대배너</td>
										<td style="width: 35%"><input type="file"
											name="cosimg2file" /> <c:if
												test="${ !empty survey.testimg_l1 }">
												<img src="/admin/data/prdimg/${survey.testimg_l1}"
													style="width: 100px">
											</c:if></td>

									</tr>






								</table>

							</div>

						</div>



						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray"
								onclick="confirmToList()">목록</button>


							<button type="button" class="btn btn-purple"
								onclick="fn_formDel()">삭제</button>

							<input type="button" class="btn btn-orange" value="저장"
							onclick="fn_formSv()"
							>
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
		console.log(document.getElementById("showset").value);
	}else{
		document.getElementById("showset").value = "N";
		console.log(document.getElementById("showset").value);
	}
}
</script>
									
<script>
	function confirmToList() {

		location.href = "surveyList";

	}
	
	function fn_formSv() {
		
		
		
		if ( document.getElementById("prior").value != "" 
		) {
			
			document.getElementById("showset").value = "N";
			
		} else {
			
			document.getElementById("showset").value = "Y";
		}
		
			document.form1.action = "surveySave";
			document.form1.submit();
		
	}
	function fn_formDel() {
		var isDel = confirm('시험신청정보, 시험답안제출정보 등도 같이 삭제 됩니다. 삭제하시겠습니까?');
		if (isDel) {
			document.form1.action = "surveyDelete";
			document.form1.submit();
		}
	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


