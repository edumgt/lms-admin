<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />
<!-- Q11 -->
<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #333; 
	font-weight: 500; text-align: left; height: 360px; background-color: #fcfcfc; overflow:auto;">
	${khqsvo.qstsubject}</div>
	
<div style="height:50px;padding:11px;text-align:center;">${khqsvo.qstword}</div>
<div
	style="padding: 8px; border: 1px solid #ddd; font-size: 13px; color: #222; font-weight: 600;">
	
	<input type="text" id="AAA_1"
		style="width: 99%; height: 34px; padding: 5px; font-size: 15px">
</div>
<div style="display: none">
	<c:forEach var="listAns" items="${listAns}" varStatus="status">
		<p id="goodans${status.index+1}">${listAns.answord}</p>
	</c:forEach>
	<input type="text" id="result">
</div>

<script>

function ansadd(_spantxt){
		
	document.getElementById("AAA_1").value = document.getElementById("AAA_1").value + " " +
	document.getElementById(_spantxt).innerText;
	document.getElementById(_spantxt).remove();
	
}

</script>

<script>
var user_ans;
var ans_check;

    function chkVal() {
      var _val = document.getElementById("AAA_1").value.trim();
      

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