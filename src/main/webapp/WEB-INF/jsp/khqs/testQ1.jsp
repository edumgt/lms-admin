<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />

<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #222; text-align: left; 
	height: 250px; background-color: #fcfcfc; overflow: auto;">
	${khqsvo.qstsubject}</div>

<div
	style="padding: 10px; padding-top: 10px; border: 1px solid #ccc; color: #333; height: 230px;overflow: auto;">
	<c:forEach var="listAns" items="${listAns}" varStatus="status">
		<div
			style="scroll-x:auto;width:99%;margin-bottom:10px;<c:if test="${status.index eq 0}">display:none</c:if>">

			<input
				style="display: inline-block; cursor: pointer; 
				height: 25px; width: 20px; border: 1px solid #222; line-height: 20px; 
				text-align: left; font-size: 12px;"
				type="radio" name="ansrdo" id="ans${listAns.sn}"
				value="${listAns.answord}"> 
				<label for="ans${listAns.sn}"
				style="display: inline-block; 
				vertical-align: top; 
				text-align: left; 
				
				<c:if test="${fn:length(listAns.answord) gt 120}">
				font-size: 12px;
				</c:if>
				<c:if test="${fn:length(listAns.answord) lt 119}">
				font-size: 14px;
				</c:if>
				
				">${listAns.answord}</label>

		</div>

	</c:forEach>

</div>

<div style="display: none">
	<p id="goodans1">${Q1RAns.answord}</p>
	<input type="text" id="result">
</div>

<script>
	var user_ans;
	var ans_check;
	
    function chkVal() {

    	
    	if ( document.querySelector('input[name="ansrdo"]:checked') == undefined ) {
    		
    		toastralert("답을 선택하세요");
    		ans_check = "";
    		
    	}
    	else {
    		
    		var _val = document.querySelector('input[name="ansrdo"]:checked').value;
    		
    		var _good = document.getElementById("goodans1").innerText;
    	      
    	      if (_good === _val) {
    	        document.getElementById("result").value = "정답입니다.";
    	        document.getElementById("modal-body-span").style.color = "#2222cc";
    	      } else {


    	          document.getElementById("result").value = "오답입니다.";
    	          document.getElementById("modal-body-span").style.color = "#cc2222";

    	        
    	      }

    	      document.getElementById("modal-body-span").innerText = document.getElementById("result").value;
    	      
    		  user_ans = _val;
    		  
    	      sendans();
    	}
    	
    	console.log(ans_check);

      
    }
  </script>


<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />
