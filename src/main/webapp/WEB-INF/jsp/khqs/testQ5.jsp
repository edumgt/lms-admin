<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />



	<div
		style="line-height: 35px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #333; 
		text-align: left; height: 230px; background-color: #fcfcfc;overflow:auto;">
		<p style="font-size: 17px; margin-bottom: 0px">
			${khqsvo.qstsubject}</p>
		<p style="font-size: 17px; margin-top: -5px; margin-bottom: 10px">
			${khqsvo.qstsubject2}</p>
		<div style="margin-top: 20px">
			<button type="button" class="btn btn-success"
				onclick="javascript:chkVal1('O')"
				style="font-size: 25px; font-weight: 900">O</button>
			<button type="button" class="btn btn-warning"
				onclick="javascript:chkVal1('X')"
				style="font-size: 26px; font-weight: 900">X</button>
		<div id="Q1"
			style="margin-left: 80px; margin-top: -50px; width: 80%; text-align: left; display: none;">
			<input type="text" placeholder="틀린부분을 입력하세요" id="A_1"
				style="margin-left: 30px; width: 250px; height: 30px; padding: 5px; font-size: 16px">
			<span id="S_1" style="margin-left: 20px; margin-right: 20px;">=></span>
			<input type="text" placeholder="고친부분을 입력하세요" id="B_1"
				style="width: 250px; height: 30px; padding: 5px; font-size: 16px">
		</div>

		</div>


	</div>

	<!-- div
		style="margin-top: 30px; line-height: 35px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #333; 
		text-align: left; height: 230px; background-color: #fcfcfc;">
		<p style="font-size: 17px; margin-bottom: 0px">${khqsvo.qstword}</p>
		<p style="font-size: 15px; margin-top: -5px; margin-bottom: 10px">
			${khqsvo.qstword2}</p>
		
		<div style="margin-top: 20px">
			<button type="button" class="btn btn-success"
				onclick="javascript:chkVal2('O')"
				style="font-size: 25px; font-weight: 900">O</button>
			<button type="button" class="btn btn-warning"
				onclick="javascript:chkVal2('X')"
				style="font-size: 26px; font-weight: 900">X</button>
			<div id="Q2"
				style="margin-left: 80px; margin-top: -50px; width: 80%; text-align: left; display: none;">
				<input type="text" placeholder="틀린부분을 입력하세요" id="A_2"
					style="margin-left: 30px; width: 250px; height: 30px; padding: 5px; font-size: 16px">
				<span id="S_1" style="margin-left: 20px; margin-right: 20px;">=></span>
				<input type="text" placeholder="고친부분을 입력하세요" id="B_2"
					style="width: 250px; height: 30px; padding: 5px; font-size: 16px">
			</div>

		</div>


	</div -->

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
      var _val = document.getElementById("A_1").value + " " + document.getElementById("B_1").value;

      //console.log(_val);

      <c:forEach var="listAns" items="${listAns}" varStatus="status">
  	  	  if (document.getElementById("goodans${status.index+1}").innerText === _val.trim()) {
  	  	        document.getElementById("result").value = "정답입니다.";
  	  	  }
  	  </c:forEach>

           
      user_ans = _val;
      sendans();
      
    }
  </script>

	<script>

    function chkVal1(_v) {

      if (_v === "X") {

        document.getElementById("Q1").style.display = "block";

      }

      if (_v === "O") {

        document.getElementById("Q1").style.display = "none";
        document.getElementById("A_1").value = "O";
        document.getElementById("B_1").value = "";
        

      }
    }
  </script>
	<!-- script>

    function chkVal2(_v) {

      if (_v === "X") {

        document.getElementById("Q2").style.display = "block";

      }

      if (_v === "O") {

        document.getElementById("Q2").style.display = "none";

      }
    }
  </script -->

<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />