<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" action="studentSave" method="post"
	enctype="multipart/form-data">

	<input name="sn" type="hidden" value="${cvo.sn}"> <input
		name="usertypecode" type="hidden" value="ST"> <input
		name="userid" type="hidden" value="${cvo.userid}">


	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">회원 상세</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<div class="row">
									<div class="col-md-12 col-sm-12 col-xs-12">


										<table id="customers">

											<tr>

												<td class="tdl" style="width: 15%">회원명</td>
												<td style="width: 35%"><input name="username"
													type="text" value="${cvo.username}" class="form-control"
													style="width: 180px"></td>

												<td class="tdl" style="width: 15%">연락처</td>

												<td style="width: 35%"><input name="mobile" type="text"
													value="${cvo.mobile}" class="form-control"
													style="width: 180px" maxlength="30"></td>
											</tr>
											<tr>

												<td class="tdl" style="width: 15%">아이디</td>
												<td style="width: 35%">${cvo.userid}</td>

												<td class="tdl" style="width: 15%">비번(MD5)</td>

												<td style="width: 35%"><input name="passwd"
													type="password" value="" placeholder="변경 시에만 입력"
													style="height: 30px; width: 250px">&nbsp; <input
													type="button" class="btn btn-info" value="비번갱신"
													onclick="fm_upw()"></td>

											</tr>

											<tr>

												<td class="tdl" style="width: 15%">이메일</td>
												<td style="width: 35%"><input name="email" type="text"
													value="${cvo.email}" class="form-control"
													style="width: 60%"></td>

												<td class="tdl" style="width: 15%">학부모 휴대폰</td>

												<td style="width: 35%"><c:if
														test="${cvo.signout ne '탈퇴'}">
														<input name="job" type="text" value="${cvo.job}"
															class="form-control" style="width: 180px" maxlength="30">
													</c:if> <c:if test="${cvo.signout eq '탈퇴'}">-</c:if></td>

											</tr>
											<tr>

												<td class="tdl" style="width: 15%">출생연도</td>
												<td style="width: 35%"><select name="birthday"
													style="padding: 3px; height: 30px">
														<option value="">출생연도 선택</option>
														<c:forEach var="cnt" begin="1988" end="2015" step="1"
															varStatus="a">
															<option value="${cnt}"
																<c:if test="${ cvo.birthday eq cnt }">selected</c:if>>${cnt}년도</option>
														</c:forEach>

												</select> &nbsp;&nbsp;&nbsp; <input type="checkbox" name="memo1"
													<c:if test="${cvo.memo eq 'Y'}">checked</c:if>>
													재원생여부
													
													<input type="hidden" name="memo" value="${cvo.memo}">
													</td>

												<td class="tdl" style="width: 15%">학교/학년/반</td>
												<td style="width: 35%"><input name="addinfo3"
													type="text" value="${cvo.addinfo3}" style="width: 48%">
													<input name="addinfo4" type="text" value="${cvo.addinfo4}"
													style="width: 23%"> <input name="addinfo5"
													type="text" value="${cvo.addinfo5}" style="width: 23%">
												</td>

											</tr>

											<tr>

												<td class="tdl" style="width: 15%">최근로그인날짜</td>
												<td style="width: 35%">${cvo.logindate}</td>

												<td class="tdl" style="width: 15%">회원가입일자</td>

												<td style="width: 35%">${cvo.regdate}</td>

											</tr>
											<tr>

												<td class="tdl" style="width: 15%">비고</td>
												<td style="width: 85%" colspan="3"><textarea
														name="post" style="width: 99%; height: 50px">${cvo.post}</textarea>
												</td>

											</tr>

										</table>
									</div>
								</div>

								<div class="row" style="margin-top: 20px">
									<div class="col-md-12 col-sm-12 col-xs-12">

										<ul class="nav nav-tabs">
											<li class="active"><a data-toggle="tab" href="#home">게시글</a></li>
											<li><a data-toggle="tab" href="#menu1">시험 결과</a></li>
											<li><a data-toggle="tab" href="#menu2">수강 내역</a></li>
											<li><a data-toggle="tab" href="#menu3">클래스</a></li>
										</ul>

										<div class="tab-content">
											<div id="home" class="tab-pane fade in active">
												<table id="customers">

													<tr>

														<td class="tdl" style="width: 10%">종류</td>
														<td class="tdl" style="width: 30%">제목</td>
														<td class="tdl" style="width: *">내용</td>

													</tr>
													<c:forEach var="listqna" items="${listqna}"
														varStatus="status">
														<tr>

															<td style="text-align: center">${listqna.code}</td>
															<td style="text-align: center">${listqna.subject}</td>
															<td style="text-align: left; padding: 5px">${listqna.content}<c:if
																	test="${listqna.code eq 'ONE'}">
																	<p style="padding: 5px; background-color: #efefef">답변:
																		${listqna.category}</p>
																</c:if>

															</td>
														</tr>
													</c:forEach>
												</table>
											</div>
											<div id="menu1" class="tab-pane fade">
												<table id="customers">

													<tr>

														<td class="tdl" style="width: 15%">시험 코드</td>
														<td class="tdl" style="width: *">시험 명</td>
														<td class="tdl" style="width: 15%">점수</td>
														<td class="tdl" style="width: 15%">점수</td>

													</tr>
													<c:forEach var="examlist" items="${examlist}"
														varStatus="status">

														<tr>
															<td style="text-align: center">${examlist.testcode}</td>
															<td style="text-align: center">${examlist.subidx}</td>
															<td style="text-align: center">${examlist.totalpoint}</td>
															<td style="text-align: center">
															<a 
															class="btn btn-success"
															href="selExamRsltUser?testcode=${examlist.testcode}&memid=${cvo.userid}">상세보기</a>
															</td>
														</tr>


													</c:forEach>

												</table>
											</div>
											<div id="menu2" class="tab-pane fade">
												<table id="customers">

													<tr>

														<td class="tdl" style="width: 40%">강좌명(코드)</td>
														<td class="tdl" style="width: 35%">강의명(일련번호)</td>
														<td class="tdl" style="width: 10%">수강시간(분)</td>
														<td class="tdl" style="width: 15%">최근수강일시</td>
													</tr>

													<c:set var="leccnt" value="0" />
													<c:forEach var="suclist" items="${suclist}"
														varStatus="status">
														<c:set var="leccnt" value="${leccnt + 1}" />
														<tr>
															<td style="text-align: center">${suclist.lecname}(${suclist.leccode})</td>
															<td style="text-align: center">${suclist.movname}(${suclist.midx})</td>
															<td style="text-align: center">${suclist.total}</td>
															<td style="text-align: center">${suclist.wdate}</td>

														</tr>
													</c:forEach>

												</table>
											</div>
											
											
											<div id="menu3" class="tab-pane fade">
												<table id="customers">

													<tr>

														<td class="tdl" style="width: 40%">반 이름</td>
														<td class="tdl" style="width: 30%">일정</td>
														<td class="tdl" style="width: 30%">등원요일</td>
														
													</tr>

													<c:set var="leccnt" value="0" />
													<c:forEach var="bblist" items="${bblist}"
														varStatus="status">
														
														<tr>
															<td style="text-align: center">${bblist.cu_memo}</td>
															<td style="text-align: center">${bblist.cu_use_day}~${bblist.cu_use_time}</td>
															<td style="text-align: center">
															
															<c:if test="${fn:indexOf(bblist.cu_opt3, '1') != -1}">월&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '2') != -1}">화&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '3') != -1}">수&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '4') != -1}">목&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '5') != -1}">금&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '6') != -1}">토&nbsp;</c:if>
															<c:if test="${fn:indexOf(bblist.cu_opt3, '7') != -1}">일&nbsp;</c:if>
															
															
															
															</td>
															

														</tr>
													</c:forEach>

												</table>
											</div>
											
										</div>
									</div>
								</div>





								<div class="row" style="margin-top: 20px">
									<div class="col-md-12 col-sm-12 col-xs-12">
										<div class="form-group" style="margin-top: 10px">

											<button type="button" class="btn btn-gray"
												onclick="fn_formRtn()">목록</button>

											<button type="button" class="btn btn-orange"
												onclick="fn_formSv()">저장</button>
												
											<button type="button" class="btn btn-purple"
												onclick="fn_formDel()">삭제</button>

											<button type="button" class="btn btn-warning"
												onclick="fn_formDel3()">탈퇴처리</button>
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
	function fn_formSv() {

		if ( document.form1.memo1.checked ) {
			document.form1.memo.value = "Y";
		} else {
			document.form1.memo.value = "N";
		}
		
		if(confirm('회원정보를 수정하겠습니까?')){
			document.form1.submit();
		}
			else{
			
		}

	}

	function fn_formRtn() {
		document.formList.submit();

	}
	
	
	function fn_formDel() {

		<c:if test="${ leccnt > 0 }">

		alert("수강 정보가 있어서 삭제가 불가능 합니다.");

		</c:if>

		<c:if test="${ leccnt < 1 }">

		if (confirm("정보 삭제시 시스템에 영향을 줄수 있습니다.삭제하시겠습니까?")) {

			document.form1.action = "studentDelete";
			document.form1.submit();

		}

		</c:if>

	}
	
	
	
	function fn_formDel3() {
		if(confirm('복구 불가한 정보로 갱신 됩니다.탈퇴처리 하겠습니까?')){
			document.form1.action = "studentSignOut";
			document.form1.submit();
		}else{
			
		}

	}
	
	function fm_upw() {
		
		document.form2.target="_hid_edumgt_";
		document.form2.action = "UserPwEncUpdate";
		document.form2.submit();
	}
	
</script>


<form name="form2" action="UserPwEncUpdate" method="post"
	target="_hid_edumgt_">
	<input type="hidden" name="userid" value="${cvo.userid}"> <input
		type="hidden" name="mobile" value="${cvo.mobile}"> <input
		type="hidden" name="username" value="${cvo.username}">
</form>

<form name="formList" action="studentList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />