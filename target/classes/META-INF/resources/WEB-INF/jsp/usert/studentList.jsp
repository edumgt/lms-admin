<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<form id="form1" name="form1" method="post" action="studentList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="sn"
		id="sn" value="" /> <input type="hidden" name="srch" id="srch"
		value="SRCH" />

	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>


			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">수강생 목록</h2>


						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">재원여부</td>
								<td class="td_d"><select name="memo"
									style="width: 200px; height: 35px; padding: 5px; font-size: 15px">

										<option value=""
											<c:if test="${searchVO.memo eq ''}">selected</c:if>>전체</option>

										<option value="Y"
											<c:if test="${searchVO.memo eq 'Y'}">selected</c:if>>재원생</option>
										<option value="N"
											<c:if test="${searchVO.memo eq 'N'}">selected</c:if>>온라인가입</option>


								</select></td>



								<td class="td_h">이름</td>
								<td class="td_d"><input type="text" name="username"
									style="width: 95%" value="${searchVO.username}"></td>

								<td class="td_h">아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>

								<td class="td_h">휴대폰번호</td>
								<td class="td_d"><input type="text" name="mobile"
									style="width: 180px" value="${searchVO.mobile}"></td>



								<td class="td_d" rowspan="2"
									style="text-align: center; padding: 10px"><a
									href="studentExcel"><img src="images/excel.png"></a>&nbsp;

									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button> <br> <input
									type="button" class="btn btn-warning" onclick="fn_smsList()"
									value="재원생엑셀등록"> <!-- button type="button" class="btn btn-purple"
										onclick="fn_emailList()">Email 발송</button --></td>



							</tr>

							<tr>
								<td class="td_h">재원생클래스</td>
								<td class="td_d"><select name="bbb"
									style="width: 200px; height: 35px; padding: 5px; font-size: 15px">


										<option value="">전체</option>
										<c:forEach var="bblist" items="${bblist}" varStatus="status">
											<option value="${bblist.cu_no}"
												<c:if test="${searchVO.bbb eq bblist.cu_no}">selected</c:if>>${bblist.cu_memo}</option>
										</c:forEach>



								</select>
								<td class="td_h">이메일</td>
								<td class="td_d"><input type="text" name="email"
									style="width: 95%" value="${searchVO.email}"></td>



								<td class="td_h">탈퇴여부</td>
								<td class="td_d"><select name="signout"
									style="width: 180px; height: 35px; padding: 5px; font-size: 15px">



										<option value="회원"
											<c:if test="${searchVO.signout eq '회원'}">selected</c:if>>회원</option>

										<option value="탈퇴"
											<c:if test="${searchVO.signout eq '탈퇴'}">selected</c:if>>탈퇴</option>


								</select></td>


								<td class="td_h">가입일자</td>
								<td class="td_d"><input type="text" name="regdate1"
									style="width: 100px" class="datepicker"
									data-format="yyyy-mm-dd" value="${searchVO.regdate1}">~<input
									type="text" name="regdate2" style="width: 100px"
									class="datepicker" data-format="yyyy-mm-dd"
									value="${searchVO.regdate2}"></td>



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

											<th style="width: 10%">재원생구분</th>
											<th style="width: 10%">아이디</th>

											<th style="width: 10%">이름&nbsp; <a
												href="javascript:fn_orderKey('1')">▲</a> <a
												href="javascript:fn_orderKey('2')">▼</a>
											</th>

											<th style="width: 15%">가입일&nbsp; <a
												href="javascript:fn_orderKey('3')">▲</a> <a
												href="javascript:fn_orderKey('4')">▼</a></th>

											<th style="width: 20%">이메일&nbsp; <a
												href="javascript:fn_orderKey('5')">▲</a> <a
												href="javascript:fn_orderKey('6')">▼</a></th>
											<th style="width: 10%">전화&nbsp; <a
												href="javascript:fn_orderKey('7')">▲</a> <a
												href="javascript:fn_orderKey('8')">▼</a></th>


											<th style="width: 10%">SNS</th>
											<th style="width: 15%">최근접속일</th>


											<!-- th><input type="checkbox" name="allCheckbox"
												class="skin-square-red all" /></th -->

										</tr>
									</thead>
									<tbody>
										<c:forEach var="list" items="${studentList}"
											varStatus="status">
											<tr>



												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>


												<c:if test="${ list.memo eq 'Y'}">
													<td style="color: #338833">재원생</td>
												</c:if>
												<c:if test="${ list.memo eq 'N'}">
													<td style="color: #991133">온라인회원</td>
												</c:if>

												<td><a href="studentRead?userid=${list.userid}">${list.userid}</a></td>

												<c:if test="${ list.bgubun eq '탈퇴'}">
													<td style="color: #cc5555">탈퇴회원</td>
													<td>${list.regdate}</td>
													<td>-</td>
													<td>-</td>
													<td>-</td>
													<td>${list.logindate}</td>
												</c:if>
												<c:if test="${ list.bgubun ne '탈퇴'}">
													<td>${list.username}</td>
													<td>${list.regdate}</td>
													<td>${list.email}</td>
													<td>${list.mobile}</td>
													<td>${list.homepage}</td>
													<td>${list.logindate}</td>
												</c:if>





												<!-- td><input tabindex="5" type="checkbox"
													class="kakaoChecked skin-square-red"
													id="flat-checkbox-${status.index+1}" name="snList"
													value="${list.mobile}##${list.username}##${list.email}"></td -->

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
		document.form1.action = "studentList";
		document.form1.submit();
	}
	function fn_formGo() {
		document.form1.action = "studentForm";
		document.form1.submit();
	}
</script>

<script>
	function fn_orderKey(_a) {
		document.form1.action = "studentList";
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>

<script>
	function fn_smsList() {
		location.href = "excelbookupload";
		/*
		document.form1.action = "SmsInput";
		let boxes = document.querySelectorAll('.skin-flat-red');
		document.form1.submit();
		 */
	}
</script>

<script>
	function fn_emailList() {

		alert("메일 서버 연동이 안되어 발송 불가합니다.");
		//document.form1.action = "EmailInput";
		//let boxes = document.querySelectorAll('.skin-flat-red');
		//document.form1.submit();
	}
</script>



<script src="https://code.jquery.com/jquery-3.2.1.min.js"></script>
<script>
	$(document).ready(function() {
		$('.all').on('ifChecked', function() {
			$('input').iCheck('check');
		});

		$('.all').on('ifUnchecked', function() {
			$('input').iCheck('uncheck');
		});
	});
</script>

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

