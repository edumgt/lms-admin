<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<!-- START CONTENT -->
<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



		<div class="col-lg-12">
			<section class="box ">

				<header class="panel_header">
					<h2 class="title pull-left">CMS 대분류</h2>
					<div class="pull-right" style="padding-top: 10px">
						<ul class="list-unstyled" style="width: 100%">




							<li style="float: left;">
								<button type="button" class="btn btn-orange"
									onclick="fn_formGo()">신규</button> &nbsp;&nbsp;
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
										<th>#</th>

										<th>노출대상</th>



										<th>순서</th>
										<th>타이틀</th>
										<th>태그</th>

										<th>강좌노출방식</th>

										<th>노출타입</th>

										<th>연동 수</th>


									</tr>
								</thead>
								<tbody>
									<c:forEach var="listview" items="${listview}"
										varStatus="status">


										<tr>
											<td><c:out
													value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" />
											</td>

											<td>${listview.elsname}</td>




											<td>${listview.ord}&nbsp;&nbsp;<a
												href="javascript:fn_orderUp('${listview.sn}','${listview.ord}')"><span
													title="연번과 무관하게 숫자상의 차이만 있으면 됩니다.">▲</span></a> <a
												href="javascript:fn_orderDown('${listview.sn}','${listview.ord}')"><span
													title="연번과 무관하게 숫자상의 차이만 있으면 됩니다.">▼</span></a>


											</td>
											<td><a href="hpenvRead?sn=${listview.sn}">${listview.title}</a></td>
											<td><c:out value="${listview.cmstag}" /></td>

											<td><c:out value="${listview.cmstypename}" /></td>

											<td><c:if test="${listview.cspk eq '1'}">
													<span
														style="background-color: #cc7777; color: #fff; padding: 8px; border-radius: 5px">과정</span>
												</c:if> <c:if test="${listview.cspk eq '2'}">
													<span
														style="background-color: #5454aa; color: #fff; padding: 8px; border-radius: 5px">패키지</span>
												</c:if></td>

											<td>${listview.cscnt}<c:if
													test="${listview.cspk eq '1'}">과정</c:if> <c:if
													test="${listview.cspk eq '2'}">패키지</c:if>
											</td>


										</tr>
									</c:forEach>
								</tbody>
							</table>

						</div>

						<form id="form1" name="form1" method="post">
							<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />


						</form>


						<form name="form2">
							<input type="hidden" name="sn"> <input type="hidden"
								name="ord">
						</form>

						<script>
							function fn_formSubmit() {
								document.form1.submit();
							}
						
				          function fn_formGo() {
				            
				            document.form1.action = "hpenvForm";
				            document.form1.submit();
				            
				
				          }
				          
				          function fn_orderUp(_sn, _ord) {

								document.form2.sn.value = _sn;
								document.form2.ord.value = _ord;

								document.form2.action = "hpenvUp";
								document.form2.target = "_hid_edumgt_";
								document.form2.submit();
							}

							function fn_orderDown(_sn, _ord) {

								document.form2.sn.value = _sn;
								document.form2.ord.value = _ord;

								document.form2.action = "hpenvDown";
								document.form2.target = "_hid_edumgt_";
								document.form2.submit();
							}
				        </script>


					</div>
				</div>
			</section>
		</div>





	</section>
</section>
<!-- END CONTENT -->

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />