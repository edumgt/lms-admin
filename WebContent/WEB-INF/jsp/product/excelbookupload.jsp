<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" method="post" enctype="multipart/form-data"
	action="ExSave">

	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">학원생 정보 엑셀 업로드</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">

								<table id="customers">
									<tr>

										<td class="tdl" style="width: 15%">파일</td>

										<td style="width: 85%"><input type="file" name="upexfile">
										</td>

									</tr>

									<tr>

										<td class="tdl"
											style="width: 15%; color: #cc3333; font-weight: 900;">-
											엑셀파일(모든 셀은 텍스트 형식)<br> - 아이디는 Unique 해야 함. 중복 데이타 있으면,
											모두 저장 불가<br>


										</td>

										<td style="width: 85%">
											아이디/비번/이름/본인휴대폰/이메일/출생년도/보호자휴대폰/학교/학년/반 <br> <img
											src="images/exwa.jpg" style="width: 800px">
										</td>


									</tr>


								</table>


								<div class="form-group" style="margin-top: 10px">

									<button type="button" class="btn btn-orange"
										onclick="fn_formSv()">저장</button>

								</div>

							</div>


						</div>
					</div>
				</section>
			</div>





		</section>
	</section>


</form>


<script>
	function fn_formSv() {
		document.form1.action = "ExSave";
		document.form1.submit();

	}
</script>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />