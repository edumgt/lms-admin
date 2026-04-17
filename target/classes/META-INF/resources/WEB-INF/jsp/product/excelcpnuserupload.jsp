<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<form name="form1" method="post"
	enctype="multipart/form-data"
	action="proExSave"
	>
	

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">쿠폰-사용자 연결자료 업로드</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">




								<table id="customers">
									<tr>

										<td class="tdl" style="width: 15%">파일</td>

										<td style="width: 85%">
										<input type="file" name="upexfile">
										</td>



										

									</tr>
									
									<tr>

										<td class="tdl" style="width: 15%">파일형식</td>

										<td style="width: 85%">
										회원아이디/쿠폰번호 (중복 데이타가 있을 경우 오류 발생 합니다.)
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
		document.form1.action = "proExSaveCpn";
			
		document.form1.submit();
		

	}

	
	
	
</script>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />