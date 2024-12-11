<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />
<!-- Q10 -->
<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #222; 
	font-weight: 500; background-color: #fcfcfc; text-align: left; height: 400px; overflow: auto;">
	${fn:replace(fn:replace(fn:replace(khqsvo.qstsubject, '<code>(B)</code>', 
	'(B)<input type="text" id="BBB" style="border:1px solid #fff;border-bottom:1px solid #111">'), '<code>(C)</code>', 
	'(C)<input type="text" id="CCC" style="border:1px solid #fff;border-bottom:1px solid #111">'), '<code>(A)</code>', 
	'(A)<input type="text" id="AAA" style="border:1px solid #fff;border-bottom:1px solid #111">')}
</div>
<div
	style="padding: 5px; border: 1px solid #ddd; font-size: 16px; color: #333; font-weight: 600; text-align: left;">
	<div style="padding:15px;text-align:center;">${khqsvo.qstword}</div>
</div>


<div
	style="padding: 8px; border: 1px solid #ddd; font-size: 15px; color: #333; font-weight: 600;">

		<table style="width:100%">
			<tr>
				<td style="width:33%;padding-right:5px;">(A)<input type="text" id="AAA_1"
					onblur="chgtext(this)"
					style="width: 93%; height: 26px; padding-top: 0px; font-size: 16px"></td>
				<td style="width:33%;padding-right:5px;">(B)<input type="text" id="BBB_1"
					onblur="chgtext(this)"
					style="width: 93%; height: 26px; padding-top: 0px; font-size: 16px"></td>
				<td style="width:33%;padding-right:5px;">(C)<input type="text" id="CCC_1"
					onblur="chgtext(this)"
					style="width: 93%; height: 26px; padding-top: 0px; font-size: 16px">
				</td>

				</tr>
	</table>
	
</div>



<div style="display: none">
	<c:forEach var="listAns" items="${listAns}" varStatus="status">
		<p id="goodans${status.index+1}">${listAns.answord}</p>

	</c:forEach>
	<input type="text" id="result">
</div>

<script>
function chgtext(_this){
	
	console.log(_this.id);
	
	if ( _this.id.indexOf("AAA_1") > -1 ) {
		document.getElementById("AAA").value = document.getElementById(_this.id).value;
	}
	if ( _this.id.indexOf("BBB_1") > -1 ) {
		document.getElementById("BBB").value = document.getElementById(_this.id).value;
	}
	if ( _this.id.indexOf("CCC_1") > -1 ) {
		document.getElementById("CCC").value = document.getElementById(_this.id).value;
	}
	
}
</script>

<script>
function ansadd(_spantxt){
		
	
	if ( document.getElementById("AAA_1").value == "") {
		document.getElementById("AAA_1").value = document.getElementById(_spantxt).innerText;
		document.getElementById("AAA").value = document.getElementById("AAA_1").value;
		document.getElementById(_spantxt).remove();
		
	}
	
	else if ( document.getElementById("BBB_1").value == "") {
		document.getElementById("BBB_1").value = document.getElementById(_spantxt).innerText;
		document.getElementById("BBB").value = document.getElementById("BBB_1").value;
		document.getElementById(_spantxt).remove();
		
	}
	
	else if ( document.getElementById("CCC_1").value == "") {
		document.getElementById("CCC_1").value = document.getElementById(_spantxt).innerText;
		document.getElementById("CCC").value = document.getElementById("CCC_1").value;
		document.getElementById(_spantxt).remove();
		
	}
	
}
</script>

<script>
var user_ans;
var ans_check;

    function chkVal() {
      var _val = document.getElementById("AAA_1").value
        + " " + document.getElementById("BBB_1").value
        + " " + document.getElementById("CCC_1").value;
      
      
      <c:forEach var="listAns" items="${listAns}" varStatus="status">
    	  if (document.getElementById("goodans${status.index+1}").innerText === _val) {
    	        document.getElementById("result").value = "정답입니다.";
    	  }
      </c:forEach>
      
	  user_ans = _val;
      sendans();
      
    }
  </script>

<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />