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
					<h2 class="title pull-left">엑셀 입력</h2>
					<div class="actions panel_actions pull-right"></div>
				</header>
				<div class="content-body">
					<div class="row">
						<div class="col-md-12 col-sm-12 col-xs-12">

							<div class="row">
								<div class="col-md-12 col-sm-12 col-xs-12">

									<form name="form1" action="ExSave" method="post"
										enctype="multipart/form-data">


										<div class="form-group" style="display: block">

											<div class="controls" style="width:100%;margin-bottom:30px">

												<input type="radio" value="1" name="rr" id="rr1" />&nbsp;강의
												목록 업로드&nbsp; <input type="radio" value="2" name="rr" id="rr2" />&nbsp;코드
												목록 업로드&nbsp; <input type="file" name="upexfile" />

											</div>

											<div class="controls" id="chapter" style="margin-top:20px">
												<div>강의 포맷</div>
												<div>과정번호/강의순서/강의명/실행시간/강의이미지/맛보기여부/mp4URL</div>
												<div>200/1001/Hash/10/202010161201098351.PNG/N/http://v.kr.kollus.com/KJg4tioW?pf=khscam-tv-full-hd</div>

											</div>

											<div class="controls" id="usercode" style="margin-top:20px">
												<div>과정 코드 포맷</div>
												<div>1차분류/2차분류/3차분류/과정분류/코드</div>
												<div>과정/개발-프로그래밍/웹 개발/HTML-CSS/HTCS</div>

											</div>
											
											
											<div class="controls" id="warning" style="margin-top:20px">
												입력 데이타의 중복, 특수문자, 데이타의 결함 등으로 오류가 날 수 있습니다.

											</div>




										</div>

										<div class="form-group" style="margin-top: 10px">


											<button type="button" class="btn btn-orange"
												onclick="fn_formSv()">업로드</button>





										</div>

									</form>

								</div>

							</div>


						</div>
					</div>
				</div>
			</section>
		</div>





	</section>
</section>
<!-- END CONTENT -->


<script>
	function fn_formSv() {
		
		var st;
		
		if (document.getElementById('rr1').checked) {
			  st = document.getElementById('rr1').value;
		}
		
		if (document.getElementById('rr2').checked) {
			  st = document.getElementById('rr2').value;
		}

		//alert(st);
	
		if ( st == "undefined" ) {
			
			alert("업로드 종류를 선택하세요");
		}else{
			document.form1.submit();
			}

	}
							
	</script>

<c:if test="${alertMsg ne ''}">
	<script>
function alertMsg(){
	alert("${alertMsg}");
}
alertMsg()
</script>
</c:if>



<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


