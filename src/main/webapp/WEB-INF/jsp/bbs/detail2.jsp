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
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">문의 상세</h2>
				</header>

				<div class="content-body">

					<form name="form1" action="bbcsSave" method="post"
						enctype="multipart/form-data">

						<input name="sn" type="hidden" class="form-control"
							value="${bbs.sn}">
						<input name="idx" type="hidden" class="form-control"
							value="${bbs.idx}">


						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table id="customers">


									<tr>


										<td class="tdl" style="width: 15%">문의 제목</td>
										<td style="width: *" colspan="3"><input name="subject"
											type="text" class="form-control" value="${bbs.subject}"></td>

									</tr>


									<tr>


										<td class="tdl" style="width: 15%">작성자아이디(이름)</td>
										<td style="width: 35%">${bbs.memid}(${bbs.name})</td>

										



										<td class="tdl" style="width: 15%">작성일자</td>
										<td style="width: 35%"><input name="wdate" type="text"
											class="form-control" value="${bbs.wdate}"></td>

										

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">내용</td>
										<td style="width: *" colspan="3"><textarea name="content"
												class="form-control" style="height: 200px" rows="2">${bbs.content}</textarea></td>

									</tr>

									
								</table>

							</div>

						</div>


						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray" onclick="fn_formRtn()">목록</button>

							<button type="button" class="btn btn-purple"
								onclick="fn_formDel()">삭제</button>

							<!-- button type="button" class="btn btn-orange"
								onclick="fn_formSv()">저장</button -->
						</div>




					</form>
					<script>
						function fn_formSv() {
							document.form1.submit();
						}
						function fn_formRtn() {
							document.formList.submit();

						}
						function fn_formDel() {
							document.form1.action = "bbsDelete";
							document.form1.submit();

						}
					</script>

				</div>
			</section>
		</div>

	</section>
</section>


<form name="formList" action="bbcsList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


