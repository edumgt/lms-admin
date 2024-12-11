<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="StudyPList">

	<input type="hidden" name="orderKeyword" id="orderKeyword"
		value="${searchVO.orderKeyword}" /> <input type="hidden" name="sn"
		id="sn" value="" /> <input type="hidden" name="srch" id="srch"
		value="SRCH" />

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">

					<header class="panel_header">
						<h2 class="title pull-left">수강후기 목록</h2>
						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">강좌</td>
								<td class="td_d"><select id="selectlcode"
									style="width: 380px; padding: 10px" name="code2">
										<option value="">::강좌 선택::</option>
										<c:forEach var="courseList" items="${courseList}"
											varStatus="status">
											<option
												<c:if test="${courseList.cosn eq searchVO.code2}">selected</c:if>
												value=<c:out value="${courseList.cosn}"/>><c:out
													value="${courseList.cotitle}" /></option>
										</c:forEach>
								</select></td>

								<td class="td_h">작성일자</td>
								<td class="td_d"><input type="text" name="wdate1"
									style="width: 110px" class="datepicker" data-format="yyyy-mm-dd"
									value="${searchVO.wdate1}">~<input type="text"
									name="wdate2" style="width: 110px" class="datepicker"
									data-format="yyyy-mm-dd" value="${searchVO.wdate2}"></td>

								
								<td class="td_d">
								<button type="button"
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


											<th style="width: 15%">작성자</th>

											<th style="width: 8%">하트수</th>


											

											<th style="width: *">내용</th>


											<th style="width: 15%">날짜</th>
											
											<th style="width: 15%">메인노출</th>




										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>

												<td>${listview.memid}(${listview.name})</td>

												<td>${listview.star}</td>

												

												<td>${listview.content}</td>

												<td>${listview.wdate}</td>
												
												<td>
												<c:if test="${listview.recom eq '1'}"><span style="color:#ee0000">메인노출 중</span></c:if>
												<c:if test="${listview.recom ne '1'}">비노출</c:if>
												&nbsp;
												<a href="javascript:fn_upmain('${listview.idx}','${listview.recom}')">변경</a>
												</td>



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

<form name="form2" action="postUpMain" target="_hid_edumgt_">
<input type="hidden" name="sn">
<input type="hidden" name="type">
</form>

<script>
function fn_upmain(_sn,_type){

	document.form2.sn.value = _sn;
	document.form2.type.value = _type;
	document.form2.submit();
	
	
}
</script>

<script>
	function fn_formSubmit() {
		document.form1.action = "StudyPList";
		document.form1.submit();
	}
</script>



<script>
	function fn_formGo() {
		location.href = "StudyPForm";
	}
</script>

<script>
	function fn_readGo(_a) {
		document.form1.sn.value = _a;
		document.form1.action = "StudyPRead";
		document.form1.submit();
	}
</script>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
