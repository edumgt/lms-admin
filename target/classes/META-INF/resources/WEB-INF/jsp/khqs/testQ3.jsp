<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />

<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #222; text-align: left; height: 290px; background-color: #fcfcfc; overflow: auto;">
	${khqsvo.qstsubject}</div>

<div
	style="background-color: #f3f3f3; padding: 10px; padding-top: 10px; border: 1px solid #ccc; color: #333; height: 220px;">

	<input type="text" placeholder="답안을 입력하세요" name="ansq2" id="ansq2"
		style="width: 300px; height: 30px; padding: 5px; font-size: 16px">

</div>


	<div style="display: none">
		<c:forEach var="listAns" items="${listAns}" varStatus="status">
			<p id="goodans${status.index+1}">${listAns.answord}</p>

		</c:forEach>
		<input type="text" id="result">
	</div>



<script>
	var user_ans;
	var ans_check;
	
    function chkVal() {

    	
    	if ( document.getElementById("ansq2").value == "" ) {
    		
    		toastralert("답을 선택하세요");
    		ans_check = "";
    		
    	}
    	else {
    		
    		var _val = document.getElementById("ansq2").value;
    		
    		
    	      
    	      
    		<c:forEach var="listAns" items="${listAns}" varStatus="status">
  	  	  if (document.getElementById("goodans${status.index+1}").innerText === _val.trim()) {
  	  	        document.getElementById("result").value = "정답입니다.";
  	  	  }
  	  	  </c:forEach>
    		
    		
    		

    	      //document.getElementById("modal-body-span").innerText = document.getElementById("result").value;
    	      
    		  user_ans = _val;
    		  
    	      sendans();
    	}
    	
    	console.log(ans_check);

      
    }
  </script>


<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />
