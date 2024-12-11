<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
			<section class="box ">

				<form id="form1" name="form1" method="post" action="ExamUserList">
					<input type="hidden" name="orderKeyword" id="orderKeyword"
						value="${searchVO.orderKeyword}" /> <input type="hidden"
						name="sn" id="sn" value="" /> <input type="hidden" name="srch"
						id="srch" value="SRCH" />

					<header class="panel_header">
						<h2 class="title pull-left">시험 신청 목록</h2>
						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">시험 선택</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 300px; padding: 10px" name="code2">
										<option value="">::시험 선택::</option>
										<c:forEach var="courseList" items="${courseList}"
											varStatus="status">
											<option
												<c:if test="${courseList.testcode eq searchVO.code2}">selected</c:if>
												value='<c:out value="${courseList.testcode}"/>'><c:out
													value="${courseList.cotitle}" /></option>
										</c:forEach>
								</select></td>

								<td class="td_h">수강생명</td>
								<td class="td_d"><input type="text" name="username"
									style="width: 95%" value="${searchVO.username}"></td>

								<td class="td_h">수강생아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>

								<td class="td_d"><a href="examuserExcel"><img
										src="images/excel.png"></a>&nbsp;
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">시험신청대행</button></td>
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
											<th>시험명</th>
											<th>구매가</th>
											<th>신청일자</th>
											<th>취소관리</th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="courseserList" items="${courseserList}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>

												<td>${courseserList.username}(${courseserList.userid} )</td>
												<td>${courseserList.title}</td>
												<td><fmt:formatNumber value="${courseserList.price}"
														pattern="\#,###" /></td>
												<td>${courseserList.wdate}</td>
												<td><input type="button" value="취소처리"
													onclick="deleteCosUserVw('${courseserList.userid}')"
													class="btn btn-purple"></td>
											</tr>

											<tr>
												<td colspan="9"
													style="height: 30px; border-top: 1px solid #999; background-color: #fefefe">
													<div id="tr${courseserList.userid}"
														style="display: none; width: 100%">
														환불금액:&nbsp;&nbsp;<input type="text"
															id="refund${courseserList.userid}"
															style="width: 180px; height: 30px" value="0"> <br>
														취소사유:&nbsp;&nbsp;<input type="text"
															id="reason${courseserList.userid}"
															style="width: 80%; height: 30px"> &nbsp; <input
															type="button" value="취소저장"
															onclick="deleteCosUser('${courseserList.userid}')"
															class="btn btn-info">
													</div>
												</td>
											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
							<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
						</div>

					</div>
				</form>

			</section>


		</div>
	</section>
</section>


<form action="deleteExamUser" method="post" name="form2">
	<input name="userid" value="" type="hidden"> <input
		name="courseid" value="${searchVO.code2}" type="hidden"> <input
		name="reason" value="" type="hidden"> <input name="refund"
		value="" type="hidden">
</form>

<script>
	function fn_formSubmit() {
		document.form1.action = "ExamUserList";
		document.form1.submit();
	}

	function fn_formGo() {
		document.form1.action = "ExamUserForm";
		document.form1.submit();
	}

	function deleteCosUser(_userid) {

		if (document.getElementById("reason" + _userid).value == "") {

			alert("취소사유를 작성해주세요");
			document.getElementById("reason" + _userid).focus();
		} else {

			if (confirm("신청을 취소하시겠습니까?")) {

				document.form2.reason.value = document.getElementById("reason"
						+ _userid).value;
				document.form2.refund.value = document.getElementById("refund"
						+ _userid).value;
				document.form2.submit();

			} else {

			}

		}

	}

	function deleteCosUserVw(_userid) {

		document.getElementById("tr" + _userid).style.display = "block";
		document.form2.userid.value = _userid;

	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

<div class="modal" id="myModal" tabindex="-1" role="dialog"
	aria-labelledby="ultraModal-Label" aria-hidden="true">
	<div class="modal-dialog modal-side modal-bottom-right">
		<div class="modal-content">
			<div class="modal-header" style="background-color: #eee">
				<h5 class="modal-title" style="font-weight: 700; text-align: left"></h5>
			</div>
			<div class="modal-body"
				style="font-weight: 700; text-align: center; height: 80px; padding-top: 20px">


			</div>

			<div class="img-loader"
				style="text-align: center; height: 50px; width: 100%; padding-bottom: 10px">

			</div>

			<div class="modal-footer">
				<button data-dismiss="modal" class="btn btn-primary" type="button"
					id="modalCloseButton">닫기</button>
			</div>
		</div>
	</div>
</div>