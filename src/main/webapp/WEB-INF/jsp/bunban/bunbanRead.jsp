<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">

			<header class="panel_header">
				<h2 class="title pull-left">클래스 정보 상세</h2>
				<div class="actions panel_actions pull-right"></div>
			</header>

			<div class="content-body">


				<div class="row">
					<div class="col-md-12 col-sm-12 col-xs-12">

						<form name="form1" action="bunbanSave" method="post"
							enctype="multipart/form-data">

							<input name="cu_no" type="hidden" value="${bInfo.cu_no}">


							<table id="customers">
								<tr>



									<td class="tdl" style="width: 15%">반 번호</td>

									<td style="width: 35%"><input name="cu_number" type="text"
										readonly class="form-control" value="${bInfo.cu_number}"
										style="width: 100%"></td>

									<td class="tdl" style="width: 15%">대상</td>

									<td style="width: 35%"><input name="cu_explan" type="text"
										class="form-control" value="${bInfo.cu_explan}"
										style="width: 100%"></td>



								</tr>
								<tr>
									<td class="tdl" style="width: 9%">반 이름</td>

									<td style="width: 35%"><input name="cu_memo" type="text"
										class="form-control" style="width: 100%"
										value="${bInfo.cu_memo}"></td>


									<td class="tdl">기간</td>

									<td style="width: 35%"><input name="cu_use_day"
										type="text" class="datepicker" data-format="yyyy-mm-dd"
										value="${bInfo.cu_use_day}" style="width: 170px"> ~<input
										name="cu_use_time" type="text"
										value="<c:out value="${bInfo.cu_use_time}"/>"
										class="datepicker" data-format="yyyy-mm-dd"
										style="width: 170px"></td>

								</tr>
								<tr>
									<td class="tdl">강사</td>
									<td><input name="cu_opt1" type="text" class="form-control"
										value="${bInfo.cu_opt1}" style="width: 100%"></td>

									<td class="tdl">비고</td>

									<td><input name="cu_opt5" type="text" class="form-control"
										value="${bInfo.cu_opt5}" style="width: 100%"></td>
								</tr>

								<tr>

									<td class="tdl">요일설정</td>

									<td><input class="iCheck" type="checkbox" name="dayofweek"
										value="1"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '1') != -1}">checked="checked"</c:if>>월&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="2"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '2') != -1}">checked="checked"</c:if>>화&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="3"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '3') != -1}">checked="checked"</c:if>>수&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="4"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '4') != -1}">checked="checked"</c:if>>목&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="5"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '5') != -1}">checked="checked"</c:if>>금&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="6"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '6') != -1}">checked="checked"</c:if>>토&nbsp;&nbsp;&nbsp;
										<input class="iCheck" type="checkbox" name="dayofweek"
										value="7"
										<c:if test="${fn:indexOf(bInfo.cu_opt3, '7') != -1}">checked="checked"</c:if>>일

									</td>

									<td class="tdl">-</td>

									<td>-</td>
								</tr>
							</table>


							<div class="form-group"
								style="margin-top: 20px; text-align: right">

								<button type="button" class="btn btn-gray"
									onclick="fn_formRtn()">목록</button>
								<button type="button" class="btn btn-orange"
									onclick="fn_formSv()">저장</button>

								<button type="button" class="btn btn-purple"
									onclick="fn_formDel()">삭제</button>

							</div>
						</form>

					</div>

				</div>

				<div class="row">
					<div class="col-md-12 col-sm-12 col-xs-12">

						<ul class="nav nav-tabs">
							<li class="active"><a data-toggle="tab" href="#home"> 학생
									목록</a></li>
							<li><a data-toggle="tab" href="#menu1">강좌 목록</a></li>
							<li><a data-toggle="tab" href="#menu2">공지사항</a></li>

						</ul>

						<div class="tab-content"
							style="border: 1px solid #fff; border-top: 2px solid #999">
							<div id="home" class="tab-pane fade in active">

								<ul class="list-unstyled">


									<li style="float: left; width: 45%; border: 1px solid #ddd"><span
										style="border-radius: 20px; background-color: #333; color: #fff; padding: 10px 30px 10px 30px">
											미 배정 학생 </span><br> <br>

										<form action="updBunBan1" name="ff1" target="_hid_edumgt_">
											<input name="cu_no" type="hidden" value="${bInfo.cu_no}">
											<p style="overflow: auto; width: 100%; padding-left: 20px;">

												<c:forEach var="listuser1" items="${listuser1}"
													varStatus="status">

													<input class="iCheck" type="checkbox" name="chk1"
														value="${listuser1.id}">&nbsp;
										${listuser1.name}(${listuser1.id})-${listuser1.addinfo3}/${listuser1.addinfo4}/${listuser1.addinfo5}
											<br>
												</c:forEach>

											</p>
										</form></li>

									<li style="float: left; width: 10%; padding-top: 80px">
										<p style="width: 100%; text-align: center">
											<input type="button" class="btn btn-success"
												onclick="javascript:document.ff1.submit()"
												style="font-size: 18px; font-weight: 600"
												value="반으로 배정 &gt;"> <br> <br> <input
												type="button" class="btn btn-info"
												onclick="javascript:document.ff2.submit()"
												style="font-size: 18px; font-weight: 600"
												value="&lt; 반에서 제외">
										</p>
									</li>

									<li style="float: left; width: 45%; border: 1px solid #ddd"><span
										style="border-radius: 20px; background-color: #333; color: #fff; padding: 10px 30px 10px 30px">
											배정 학생 </span><br> <br>

										<form action="updBunBan2" name="ff2" target="_hid_edumgt_">
											<input name="cu_no" type="hidden" value="${bInfo.cu_no}">
											<p style="overflow: auto; width: 100%; padding-left: 20px;">
												<c:forEach var="listuser2" items="${listuser2}"
													varStatus="status">

													<input class="iCheck" type="checkbox" name="chk1"
														value="${listuser2.id}">&nbsp;
										${listuser2.name}(${listuser2.id})-${listuser2.addinfo3}/${listuser2.addinfo4}/${listuser2.addinfo5}
											<br>

												</c:forEach>

											</p>
										</form></li>

								</ul>


							</div>

							<div id="menu1" class="tab-pane fade">

								<ul class="list-unstyled">


									<li style="float: left; width: 45%; border: 1px solid #ddd"><span
										style="border-radius: 20px; background-color: #333; color: #fff; padding: 10px 30px 10px 30px">
											미 배정 강좌 </span><br> <br>

										<form action="updBunBan3" name="ff3" target="_hid_edumgt_">
											<input name="cu_no" type="hidden" value="${bInfo.cu_no}">
											<p style="overflow: auto; width: 100%; padding-left: 20px;">

												<c:forEach var="listlec1" items="${listlec1}"
													varStatus="status">

													<input class="iCheck" type="checkbox" name="chk1"
														value="${listlec1.leccode}">&nbsp;
										${listlec1.lecname}(${listlec1.leccode})
											<br>
												</c:forEach>

											</p>
										</form></li>

									<li style="float: left; width: 10%; padding-top: 80px">
										<p style="width: 100%; text-align: center">
											<input type="button" class="btn btn-success"
												onclick="javascript:document.ff3.submit()"
												style="font-size: 18px; font-weight: 600"
												value="반으로 배정 &gt;"> <br> <br> <input
												type="button" class="btn btn-info"
												onclick="javascript:document.ff4.submit()"
												style="font-size: 18px; font-weight: 600"
												value="&lt; 반에서 제외">
										</p>
									</li>

									<li style="float: left; width: 45%; border: 1px solid #ddd"><span
										style="border-radius: 20px; background-color: #333; color: #fff; padding: 10px 30px 10px 30px">
											배정 강좌</span><br> <br>

										<form action="updBunBan4" name="ff4" target="_hid_edumgt_">
											<input name="cu_no" type="hidden" value="${bInfo.cu_no}">
											<p style="overflow: auto; width: 100%; padding-left: 20px;">
												<c:forEach var="listlec2" items="${listlec2}"
													varStatus="status">

													<input class="iCheck" type="checkbox" name="chk1"
														value="${listlec2.leccode}">&nbsp;
										${listlec2.lecname}(${listlec2.leccode})
											<br>

												</c:forEach>

											</p>
										</form></li>

								</ul>


							</div>

							<div id="menu2" class="tab-pane fade">

								<div
									style="margin-top: 15px; padding: 10px; background-color: #fefefe; border-bottom: 1px solid #ddd">

									<form action="bbBbsSave" name="bbf0" target="_hid_edumgt_">
										<input name="bbstype" type="hidden" value="${bInfo.cu_no}">
										<p style="padding: 5px;">
											<span
												style="background-color: #555; color: #fff; padding: 10px">제목</span>
											<input style="width: 100%;padding:5px" type="text" value="" name="title">
										</p>
										<p style="padding: 5px; margin-top: -6px">
											<span
												style="background-color: #555; color: #fff; padding: 10px">내용</span>
											<input style="width: 100%;padding:5px" type="text" value="" name="memo1">
										</p>
										<p style="text-align: right; margin-top: -6px">
											<button class="btn btn-success">저장</button>
										</p>
									</form>
								</div>


								<c:forEach var="bblist" items="${bblist}" varStatus="status">

									<div
										style="margin-top: 15px; padding: 10px; background-color: #fefefe; border-bottom: 1px solid #ddd">

										<form action="bbBbsDel" name="bbf${status.count}"
											target="_hid_edumgt_">
											<input name="sn" type="hidden" value="${bblist.sn}">
											<p style="padding: 5px;">
												<span
													style="background-color: #555; color: #fff; padding: 10px">제목</span>
												<input style="width: 100%;padding:5px" type="text"
													value="${bblist.title}" name="title">
											</p>
											<p style="padding: 5px; margin-top: -6px">
												<span
													style="background-color: #555; color: #fff; padding: 10px">내용</span>
												<input style="width: 100%;padding:5px" type="text"
													value="${bblist.memo1}" name="memo1">
											</p>

											<p style="text-align: right; margin-top: -6px">
												<button class="btn btn-purple">삭제</button>
											</p>
										</form>
									</div>

								</c:forEach>


							</div>
						</div>
					</div>
				</div>
			</div>

		</div>

	</section>
</section>

<script>
	function fn_formSv() {

		document.form1.submit();

	}
	function fn_formRtn() {
		document.formList.submit();

	}
	function fn_formDel() {

		document.form1.action = "bunbanDelete";
		document.form1.submit();

	}
</script>

<form name="formList" action="bunbanList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
