<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<form id="form1" name="form1" method="post" action="bbcsList">
	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="srch"
		id="srch" value="SRCH" /> <input type="hidden" name="sn" id="sn"
		value="" />

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">과정별 문의하기 목록</h2>



						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">작성일자</td>
								<td class="td_d"><input type="text" name="wdate1"
									style="width: 90px" class="datepicker" data-format="yyyy-mm-dd"
									value="${searchVO.wdate1}">~<input type="text"
									name="wdate2" style="width: 90px" class="datepicker"
									data-format="yyyy-mm-dd" value="${searchVO.wdate2}"></td>

								<td class="td_h">작성자아이디</td>
								<td class="td_d"><input type="text" name="userid"
									style="width: 95%" value="${searchVO.userid}"></td>




								<td class="td_h">제목</td>
								<td class="td_d"><input type="text" name="title"
									style="width: 95%" value="${searchVO.title}"></td>

								<td class="td_h">내용</td>
								<td class="td_d"><input type="text" name="memo1"
									style="width: 95%" value="${searchVO.memo1}"></td>

							
								<td class="td_h">과정</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 300px; padding: 10px" name="code2">
										<option value="0">::과정 선택::</option>
										<c:forEach var="courseList2" items="${courseList2}"
											varStatus="status">
											<option
												<c:if test="${courseList2.cosn eq searchVO.courseid}">selected</c:if>
												value=<c:out value="${courseList2.cosn}"/>><c:out
													value="${courseList2.cotitle}" /></option>
										</c:forEach>
								</select></td>

								
								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>
								</td>

							</tr>
						</table>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<table class="table">
									<thead>
										<tr>
											<th style="width: 5%">#</th>
											<th style="width: *">제목</th>
											<th style="width: 10%">날짜</th>
											<th style="width: 10%">작성인</th>
											<th style="width: 12%">이메일</th>
											
											
										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>
												
												<c:if test="${listview.code eq 'lec_review'}" >
												<td><a href="javascript:fn_readGo('${listview.idx}')">
												별점: ${listview.star}<br>
												
												${fn:substring(listview.content,0,15)}...
												</a>
												
												</td>
												</c:if>
												
												<c:if test="${listview.code ne 'lec_review'}" >
												<td><a href="javascript:fn_readGo('${listview.idx}')">${listview.subject}</a></td>
												</c:if>
												
												
												<td>${listview.wdate}</td>
												<td>${listview.memid}</td>
												<td>${listview.email}</td>
												
												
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
		document.form1.action = "bbcsList";
		document.form1.submit();
	}
	function fn_readGo(_a) {
		document.form1.sn.value = _a;
		document.form1.action = "bbcsRead";
		document.form1.submit();
	}
	function fn_formGo() {

		document.form1.action = "bbcsForm";
		document.form1.submit();

	}
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
