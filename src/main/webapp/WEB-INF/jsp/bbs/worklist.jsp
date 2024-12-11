<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">과정별 과제관리</h2>


					<form id="form1" name="form1" method="post" action="bbcsList">
						<input type="hidden" name="orderKeyword" id="orderKeyword"
							value="${searchVO.orderKeyword}" /> <input type="hidden"
							name="srch" id="srch" value="SRCH" /> <input type="hidden"
							name="sn" id="sn" value="" />
						<table style="width: 100%; border-collapse: collapse">
							<tr>

								<td class="td_h">과정</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 400px; padding: 10px" name="code2">
										<option value="0">::과정 선택::</option>
										<c:forEach var="courseList2" items="${courseList2}"
											varStatus="status">
											<option
												<c:if test="${courseList2.cosn eq searchVO.courseid}">selected</c:if>
												value=<c:out value="${courseList2.cosn}"/>><c:out
													value="${courseList2.cotitle}" /></option>
										</c:forEach>
								</select></td>

								<td class="td_h">작성일자</td>
								<td class="td_d"><input type="text" name="wdate1"
									style="width: 90px" class="datepicker" data-format="yyyy-mm-dd"
									value="${searchVO.wdate1}">~<input type="text"
									name="wdate2" style="width: 90px" class="datepicker"
									data-format="yyyy-mm-dd" value="${searchVO.wdate2}"></td>

								<td class="td_h">작성자아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>

								<td class="td_h">강사평가</td>
								<td class="td_d"><input type="text" name="title"
									style="width: 95%" value="${searchVO.title}"></td>

								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>
								</td>

							</tr>
						</table>

					</form>

				</header>
				<div class="content-body">
					<div class="row">
						<div class="col-md-12 col-sm-12 col-xs-12">

							<table class="table">
								<thead>
									<tr>
										<th style="width: 5%">#</th>
										<th style="width: 10%">학생명(아이디)</th>
										<th style="width: 20%">과제제목</th>

										<th style="width: 15%">과제파일</th>
										<th style="width: 15%">제출파일</th>
										<th style="width: 10%">제출일자</th>
										<th style="width: 25%">강사평가</th>


									</tr>
								</thead>
								<tbody>
									<c:forEach var="listview" items="${listview}"
										varStatus="status">


										<tr>
											<td><c:out
													value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
											</td>


											<td>${listview.userid}(${listview.username})</td>
											<td>${listview.title}</td>

											<td><a href="/admin/data/lecimg/${listview.workfile}">${listview.workfile}</td>
											<td><a href="/admin/${listview.stfile}">${listview.stfile}</a>


											</td>
											<td>${listview.wdate}</td>
											<td style="font-size:13px"><c:if test="${!empty listview.advice }">
											
												${listview.advice}<br>
												${listview.post}
												</c:if> <c:if test="${empty listview.advice }">
													<span
														style="cursor:pointer;
														color:#fff;
														background-color: #cc3333; border: 1px solid #dd0000; padding: 5px;"
														onclick="javascript:vvwwork${status.index}()">평가대기중</span>
												</c:if></td>

										</tr>

										<tr id="tr${status.index}" style="display: none">
											<td colspan="7" style="border:1px solid #ddd">
											<form action="updateWorkTT" target="_hid_edumgt_">
											<input type="hidden" name="userid" value="${listview.userid}">
											<input type="hidden" name="memo1" value="${listview.idx}">
											<input 
											placeholder="평가 제목을 입력하세요"
											type="text" style="width:90%;height:40px" name="title"></input><br><br>
											<textarea 
											placeholder="평가 내용을 입력하세요"
											name="post" style="width:90%;height:40px"></textarea>
											<button class="btn btn-orange">저장</button>
											
											</form>
											</td>
										</tr>

										<script>
											function vvwwork${status.index}(){
												
												document.getElementById("tr${status.index}").style.display="table-row";
											}
											</script>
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


<script>
	function fn_formSubmit() {
		document.form1.action = "worklist";
		document.form1.submit();
	}
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
