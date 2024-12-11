<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${ empty svp.edumgtsolutionanshidden }">
	<div id="btn_confirm"
		style="
		position: fixed; right: 16px; bottom: 50px; z-index: 9999; 
		width: 30%; text-align: right; height: 40px">
		
		<input 
		id="btnchksubmit"
		type="button" style="padding-left: 10px; padding-right: 10px"
			class="btn btn-primary" onclick="javascript:chkVal()" value="답안 제출">
	</div>
</c:if>
<c:if test="${ !empty svp.edumgtsolutionanshidden }">
<script>
ans_check = "check";
</script>
	<div id="btn_confirm"
		style="transition-property: height; transition-duration: 0.5s; position: fixed; border-top: 1px solid #888; 
		left: 0px; font-size: 14px; bottom: 46px; width: 100%; padding: 10px; height: 280px; 
		background-color: #f1f1f1; color: #222">
		
		<div style="width: 100%; text-align: right; padding: 5px;">
			<a href="javascript:vwvw()"
				style="background-color: #333; color: #fff; font-size: 12px; 
				width: 30px; padding: 3px; border-radius: 5px">
				<span id="vwmemo">해설닫기</span></a>
		</div>
		<div style="margin-top: -25px">
			${svp.edumgtsolutionanshidden}&nbsp;&nbsp;&nbsp;&nbsp; 정답여부:
			<c:if test="${ '1' eq svp.jumsu }">O</c:if>
			<c:if test="${ '0' eq svp.jumsu }">X</c:if>
		</div>
		
		<div style="border-top: 1px solid #555; margin-top: 10px;padding:5px;background-color:#f1f1f1">
		<div style="overflow-y: scroll;height:215px;background-color:#f1f1f1">
		<% pageContext.setAttribute("newLineChar", "\n"); %>
		${fn:replace(khqsvo.qmemo, newLineChar, "<br/>")}
		</div>
		</div>
	
	</div>

	<script>
		function vwvw() {
			//console.log(document.getElementById("btn_confirm").style.height);
			if (document.getElementById("btn_confirm").style.height === "280px") {
				document.getElementById("btn_confirm").style.height = "45px";
				document.getElementById("vwmemo").innerText = "해설보기";
			}
			else if (document.getElementById("btn_confirm").style.height === "45px") {
				document.getElementById("btn_confirm").style.height = "280px";
				document.getElementById("vwmemo").innerText = "해설닫기";
			}
		}
		vwvw();
	</script>
</c:if>


<div style="position: fixed; left: 0px; bottom: 0px; height: 45px; width: 100%; z-index: 9999; color: #fff; 
	background-color: #ef8536; padding: 5px; text-align: center">
<c:if test="${ khtestvo.ddd < 1 && sessionScope.EXAMUSERYN eq 'YES'}">
    <span style="padding-right: 160px; text-align: left; "> 
    <c:if test="${ !empty qsn && ( 1 < tord ) }">
			<i class="fas fa-chevron-left" aria-hidden="true"
				style="font-size: 28px; cursor: pointer; font-weight: 900" onclick="preview()"></i>
		</c:if>
	</span>
</c:if>
[ 제한시간: <span id="time" style="color: #fff;font-size:18px"><c:if test="${sessionScope.sessiontime eq ''}">${settime}</c:if><c:if test="${sessionScope.sessiontime ne ''}">${sessionScope.sessiontime}</c:if></span> ]

	<script>
	
	function startTimer(duration, display, _Seconds) {
	    
		var timer = duration, minutes, seconds;
	    setInterval(function () {
	        minutes = parseInt(timer / 60, 10);
	        seconds = parseInt(timer % 60, 10);

	        minutes = minutes < 10 ? "0" + minutes : minutes;
	        seconds = seconds < 10 ? "0" + seconds : seconds;

	        display.textContent = minutes + ":" + seconds;
	        
	        if ( display.textContent == "00:00") {
	        	
	        	alert("시험이 종료되었습니다.");
	        	top.close();
	        }

	        if (--timer < 0) { timer = duration;}}, 1000);
	    
	    if ( timer > 0) { 
	    	
	    }
	    
	    
	}

	window.onload = function () {
	    
		<c:if test="${sessionScope.sessiontime eq ''}">
		var Minutes = ${settime} * 60;
		var Seconds = 0;
		</c:if>
		
		<c:if test="${sessionScope.sessiontime ne ''}">
		var tmp = "${sessionScope.sessiontime}";
		var Minutes = tmp.split(":")[0] * 60 + ( parseInt( tmp.split(":")[1] ) - 2 );
		var Seconds = tmp.split(":")[1];
		</c:if>

	    display = document.querySelector('#time');
	    display1 = document.querySelector('#time');
	    startTimer(Minutes, display, Seconds);
	    
	};
	</script>

	<span id="nextviewbtn" style="padding-left: 160px; text-align: right;"> <c:if
			test="${ tord ne maxtord }"><i class="fas fa-chevron-right" aria-hidden="true" 
			style="cursor: pointer; font-size: 28px; font-weight: 900;"
				onclick="nextview()"></i></c:if></span>

</div>
<script>
	function preview() {
		document.form2.sessiontime.value = display1.textContent;
		document.form2.dir.value = "left";
		document.form2.submit();
	}
</script>
<script>
	function nextview() {
		document.form2.sessiontime.value = display1.textContent;
			<c:if test="${ empty svp.edumgtsolutionanshidden }">
			<c:if test="${ start eq 'no' }">
			chkVal();
			</c:if>
			</c:if>
		if ( ans_check == "check") {
			document.form2.dir.value = "right";
			setTimeout(function(){document.form2.submit();}, 200);
		}

	}
</script>

<form name="form2" method="post" action="teststart">
	<input type="hidden" name="sessiontime" value="">
	<input type="hidden" name="dir" value=""> <input type="hidden"
		name="tord" value="${tord}"> <input type="hidden" name="tsn"
		value="${tsn}"> <input type="hidden" name="testcode"
		value="${testcode}"> <input type="hidden" name="qsn"
		value="${qsn}"> <input type="hidden" name="qstype"
		value="${qstype}"> <input type="hidden" name="userid"
		value="${sessionScope.EXAMUSERID}">
</form>

<div style="display: none">
	시험 종류: ${khtestvo.testicon} / 시험 명칭: ${khtestvo.testname} / 시험 코드: ${testcode} / 
	시험 Key: ${tsn} / 문항 타입: ${qstype} / 문항 번호: ${qsn} / 문항 순서: ${tord}
</div>

<div class="modal fade" id="exampleModal" tabindex="-1" role="dialog"
	aria-labelledby="exampleModalLabel" aria-hidden="true">
	<div class="modal-dialog" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h5 class="modal-title" id="exampleModalLabel">확인</h5>
				<button type="button" class="close" data-dismiss="modal"
					aria-label="Close">
					<span aria-hidden="true"></span>
				</button>
			</div>
			<div class="modal-body">
				<span id="modal-body-span"></span>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-secondary" data-dismiss="modal">Close</button>
			</div>
		</div>
	</div>
</div>

<form name="edumgtsolutionansform" target="_hid_edumgt_exam_"
	action="edmsaveexam">
	<input type="hidden" name="edumgtsolutionanshidden"> <input
		type="hidden" name="examno" value="${testcode}"> <input
		type="hidden" name="jumsu" value="0"> <input type="hidden"
		name="userid" value="${sessionScope.EXAMUSERID}"> <input type="hidden"
		name="qsn" value="${qsn}">
</form>

<script>
	function sendans() {

		document.edumgtsolutionansform.edumgtsolutionanshidden.value = "${qsn}||" + user_ans;
		if (document.getElementById("result").value == "정답입니다.") {
			document.edumgtsolutionansform.jumsu.value = "1";
		} else {
			document.edumgtsolutionansform.jumsu.value = "0";
		}
		if (ans_check != "check") {
			document.edumgtsolutionansform.submit();
		}
		ans_check = "check";
		
		
		
		<c:if test="${ tord ne maxtord }">
		document.getElementById("btnchksubmit").disabled = true;
		document.getElementById("btnchksubmit").value = "완료";
		</c:if>
		
		<c:if test="${ tord eq maxtord }">
		document.getElementById("btnchksubmit").disabled = false;
		document.getElementById("btnchksubmit").style.backgroundColor  = "#333";
		document.getElementById("btnchksubmit").style.borderColor = "#555";
		document.getElementById("btnchksubmit").style.color = "#fff";
		document.getElementById("btnchksubmit").value = "시험 종료 클릭";
		document.getElementById("btnchksubmit").onclick = function() {
			alert("문제 풀이 수고 하셨습니다. 종료 합니다.");
			window.close();   			
		};
		</c:if>
		
	}
</script>
<iframe src="" id="_hid_edumgt_exam_" name="_hid_edumgt_exam_"
	style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>


<script src="http://code.jquery.com/jquery-1.7.2.min.js"></script>
<script src="/js/jquery.min.js"></script>

<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/toastr.js/latest/toastr.css"
	integrity="sha512-3pIirOrwegjM6erE5gPSwkUzO+3cTjpnV9lexlNZqvupR64iZBnOOTiiLPb9M36zpMScbmUNIcHUqKD47M719g=="
	crossorigin="anonymous" referrerpolicy="no-referrer" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/toastr.js/latest/toastr.min.js"
	integrity="sha512-VEd+nq25CkR676O+pLBnDW09R7VQX9Mdiij052gVCp5yVH3jGtH70Ho/UUv4mJDsEdTvqRCFZg0NKGiojGnUCw=="
	crossorigin="anonymous" referrerpolicy="no-referrer"></script>
<script type="text/javascript">
toastr.options = {
"closeButton" : false,
"debug" : false,
"newestOnTop" : false,
"progressBar" : true,
"positionClass" : "toast-top-right",
"preventDuplicates" : false,
"onclick" : null,
"showDuration" : "100",
"hideDuration" : "1400",
"timeOut" : "1500",
"extendedTimeOut" : "1000",
"showEasing" : "swing",
"hideEasing" : "linear",
"showMethod" : "fadeIn",
"hideMethod" : "fadeOut"
}
</script>

<script>
function toastralert(_a) {
toastr.options.preventDuplicates = true;
toastr.warning(_a);
}
</script>
</body>
</html>