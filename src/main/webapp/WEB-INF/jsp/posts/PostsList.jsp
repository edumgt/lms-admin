<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />



<form id="form1" name="form1" method="post" action="PostList">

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
						<h2 class="title pull-left">공지사항 목록</h2>
						<div class="pull-right" style="padding-top: 10px">
							<ul class="list-unstyled">
								<li style="float: left;">
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button>
								</li>




							</ul>
						</div>
					</header>

					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table class="table">
									<thead>
										<tr>
											<th style="width: 5%">#</th>

											<th style="width: *">제목</th>

											

											<th style="width: 10%">작성자</th>

											<th style="width: 20%">날짜</th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="listview" items="${listview}"
											varStatus="status">


											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
												</td>
												<td><a href="javascript:fn_readGo('${listview.idx}')">${listview.subject}</a></td>
												
												<td>${listview.memid}</td>
												
												
												<td>${listview.wdate}</td>
												
												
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
		document.form1.action="PostList";
		document.form1.submit();
	}
</script>

<script>
	function fn_orderKey(_a) {
		document.form1.action="PostList";
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>

<script>
	function fn_formGo() {
		location.href = "PostForm";
	}
</script>

<script>
	function fn_readGo(_a) {
		document.form1.sn.value = _a;
		document.form1.action = "PostRead";
		document.form1.submit();
	}
</script>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
