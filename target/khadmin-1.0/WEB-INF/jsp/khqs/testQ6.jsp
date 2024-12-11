<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />


<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #222; text-align: left; height: 350px; background-color: #fcfcfc; overflow: auto;">
	${khqsvo.qstsubject}</div>

<div
	style="padding: 5px; border: 1px solid #ddd; font-size: 14px; color: #333; font-weight: 500; height: 170px; line-height: 23px">

	<div style="width: 99%;">
		<ul style="list-style: none;">
			<li
				style="float: left; list-style: none; margin-right: 40px; width: 80px;">기호</li>
			<li style="float: left; list-style: none; margin-right: 20px;">틀린부분</li>
			<li style="float: left; list-style: none; margin-right: 20px;">=></li>
			<li style="float: left; list-style: none; margin-right: 20px;">고친부분</li>
		</ul>
	</div>
	<br>

	<div style="width: 99%">
		<ul style="list-style: none; margin-bottom: 10px;">
			<li
				style="float: left; list-style: none; margin-right: 20px; width: 100px">
				<select id="sel1" style="padding: 5px; width: 100px"
				onchange="sel1sel(this)">
				<option value="">::선택::</option>
					<option value="(A)">(A)</option>
					<option value="(B)">(B)</option>
					<option value="(C)">(C)</option>
					<option value="(D)">(D)</option>
					<option value="(E)">(E)</option>
					<option value="(F)">(F)</option>
			</select>
			</li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="A_1"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
			<li style="float: left; list-style: none; margin-right: 20px">=></li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="B_1"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
		</ul>
	</div>
	<br>

	<div style="width: 99%">
		<ul style="list-style: none; margin-bottom: 10px;">
			<li
				style="float: left; list-style: none; margin-right: 20px; width: 100px">
				<select id="sel2" style="padding: 5px; width: 100px"
				onchange="sel2sel(this)">
				<option value="">::선택::</option>
					<option value="(A)">(A)</option>
					<option value="(B)">(B)</option>
					<option value="(C)">(C)</option>
					<option value="(D)">(D)</option>
					<option value="(E)">(E)</option>
					<option value="(F)">(F)</option>
			</select>
			</li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="A_2"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
			<li style="float: left; list-style: none; margin-right: 20px">=></li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="B_2"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
		</ul>
	</div>
	<br>

	<div style="width: 99%">
		<ul style="list-style: none;">
			<li
				style="float: left; list-style: none; margin-right: 20px; width: 100px">
				<select id="sel3" style="padding: 5px; width: 100px"
				onchange="sel3sel(this)">
				<option value="">::선택::</option>
					<option value="(A)">(A)</option>
					<option value="(B)">(B)</option>
					<option value="(C)">(C)</option>
					<option value="(D)">(D)</option>
					<option value="(E)">(E)</option>
					<option value="(F)">(F)</option>
			</select>
			</li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="A_3"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
			<li style="float: left; list-style: none; margin-right: 20px">=></li>
			<li style="float: left; list-style: none; margin-right: 20px"><input
				type="text" id="B_3"
				style="width: 260px; height: 30px; padding: 5px; font-size: 16px"></li>
		</ul>
	</div>

</div>

<div style="display: none">
	<c:forEach var="listAns" items="${listAns}" varStatus="status">
		<p id="goodans${status.index+1}">${listAns.answord}</p>

	</c:forEach>
	<input type="text" id="result">
</div>

<script>
var selA;var selB; var selC;
function repl(_a){
	var _b = _a.replace("(","");
	_b = _b.replace(")","");
	return _b.charCodeAt();
}

function sel1sel(_this){
	
	if ( _this.value != "") {
	
		selA = repl(_this.value);
		
		if ( selA > selB ) {
			alert("ABC 알파벳 순서대로 선택해 주세요.");
			document.getElementById("A_1").value = "";
			document.getElementById("B_1").value = "";
			document.getElementById("sel1").selectedIndex = "0";
			document.getElementById("sel2").selectedIndex = "0";
		}
		if ( selB > selC ) {
			alert("ABC 알파벳 순서대로 선택해 주세요.");
			document.getElementById("A_2").value = "";
			document.getElementById("B_2").value = "";
			document.getElementById("sel2").selectedIndex = "0";
			document.getElementById("sel3").selectedIndex = "0";
		}
	
	}
	
}
function sel2sel(_this){
	
	if ( _this.value != "") {
		
	
		selB = repl(_this.value);
		
		if ( selA > selB ) {
			alert("ABC 알파벳 순서대로 선택해 주세요.");
			document.getElementById("A_1").value = "";
			document.getElementById("B_1").value = "";
			document.getElementById("sel1").selectedIndex = "0";
			document.getElementById("sel2").selectedIndex = "0";
		}
	
	}
}
function sel3sel(_this){
	
	if ( _this.value != "") {
		
	
		selC = repl(_this.value);
		
		if ( selB > selC ) {
			alert("ABC 알파벳 순서대로 선택해 주세요.");
			document.getElementById("A_2").value = "";
			document.getElementById("B_2").value = "";
			document.getElementById("sel2").selectedIndex = "0";
			document.getElementById("sel3").selectedIndex = "0";
		}
	
	}
}
</script>

<script>
  var user_ans;
  var ans_check;
  
    function chkVal() {
      var _val =
        document.getElementById("sel1").value + " " + document.getElementById("A_1").value + " " + document.getElementById("B_1").value
        + " " + document.getElementById("sel2").value + " " + document.getElementById("A_2").value + " " + document.getElementById("B_2").value
        + " " + document.getElementById("sel3").value + " " + document.getElementById("A_3").value + " " + document.getElementById("B_3").value

      <c:forEach var="listAns" items="${listAns}" varStatus="status">
  	  if (document.getElementById("goodans${status.index+1}").innerText === _val.trim()) {
  	        document.getElementById("result").value = "정답입니다.";
  	  }
  	  </c:forEach>
      
	  user_ans = _val.trim();
	  console.log(user_ans);
	  
	  if ( user_ans == ""){
		  alert("답안을 작성해 주세요.");
		  
	  } else {
		  sendans();
		  
	  }
	  
	  
      
      
    }
  </script>



<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />

