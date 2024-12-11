<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />
	<div class="col-lg-12">
		<section class="box bg-white" style="padding: 20px;line-height:43px;font-size:20px">
			
			- 시험 명칭: ${khtestvo.testname}<br>
			- 시험 코드: ${testcode}<br> 
			
			- 정답 오픈일정: ${khtestvo.mdate}<br>
			<c:if test='${!empty userid}'>
			- 응시자 ID: ${userid}<br>
			</c:if>
			
			- 시험 시간: ${settime}분 <br>

		</section>
	</div>
	
	<c:if test="${0 < khtestvo.ddd and yn ne '0'}">
	<script>alert("정답 확인은 ${khtestvo.mdate} 부터 가능 합니다.");window.close();</script>
	</c:if>

<script>
var ans_check = "check";
</script>
<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />
<script>
function chkVal(){}
document.getElementById("btn_confirm").style.display="none";
</script>
