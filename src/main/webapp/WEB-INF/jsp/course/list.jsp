<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form id="form1" name="form1" method="post" action="courseList">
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
						<h2 class="title pull-left">강좌 목록</h2>

						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_h">과정명</td>
								<td class="td_d"><input type="text" name="title"
									style="width: 95%" value="${searchVO.title}"></td>



								<td class="td_h">과정분류</td>
								<td class="td_d"><select name="typecode"
									style="width: 200px; height: 35px; padding: 5px; padding-bottom: 10px; font-size: 14px">
										<option value="">::선택::</option>
										<c:forEach var="selctype" items="${selctype}"
											varStatus="status">
											<option value="${selctype.catcode}"
												<c:if test="${searchVO.typecode eq selctype.catcode}">selected</c:if>>${selctype.catname}</option>
										</c:forEach>

								</select></td>




								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button></td>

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



											<th>강좌명 &nbsp; <a href="javascript:fn_orderKey('1')">▲</a>
												<a href="javascript:fn_orderKey('2')">▼</a>

											</th>



											<th>등록일자 &nbsp; <a href="javascript:fn_orderKey('3')">▲</a>
												<a href="javascript:fn_orderKey('4')">▼</a>
											</th>


											<th>노출</th>
											<th>배너이미지</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="list" items="${courseList}" varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>

												<td><a href="courseRead?sn=${list.sn}">${list.lecname}</a></td>
												<td>${list.wdate}</td>
												<td>${list.info_use}</td>

												<td><img
													src="https://www.khenglish.kr/admin/data/lecimg/${list.lecimg_r}"
													style="width: 50px"></td>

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
    document.form1.action = "courseList";
    document.form1.submit();
  }
</script>
<script>
  function fn_formGo() {
	  
	  if ( document.form1.typecode.value == "") {
    		alert("강좌분류를 선택하세요");
	  }else{
		  document.form1.action = "courseForm";
		  document.form1.submit();
	  }
  }
</script>

<script>
	function fn_orderKey(_a) {
		document.form1.action = "courseList";
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />