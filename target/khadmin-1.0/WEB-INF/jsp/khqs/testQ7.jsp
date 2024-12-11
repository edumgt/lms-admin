<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />

<!-- Q7 -->

<div
	style="line-height: 40px; padding: 5px; 
	padding-top:10px; border: 1px solid #999; font-size: 13px; color: #333; 
	font-weight: 500; background-color: #fcfcfc; text-align: left; height: 320px; overflow:auto;">

	${fn:replace(fn:replace(fn:replace(khqsvo.qstsubject
	, '<code>(B)</code>', '(B) <span class="container2 answer" id="BBB"></span>'
	)
	, '<code>(C)</code>', '(C) <span class="container2 answer" id="CCC"></span>'
	)
	, '<code>(A)</code>', '(A) <span class="container2 answer" id="AAA"></span>'
	)
	}
</div>

<div
	style="padding: 5px; border: 1px solid #ddd; font-size: 16px; color: #333; font-weight: 600; text-align: left;">

	<div class="container2"
		style="height: 120px; line-height: 36px; background-color: #fff; border: 1px solid #999; width: 99%">
		${khqsvo.qstword}</div>
</div>

<div
	style="padding: 8px; border: 1px solid #ddd; font-size: 15px; color: #333; font-weight: 600;">

		<table style="width:100%">
			<tr>
				<td style="width:33%;padding-right:5px;">(A)<input type="text" id="AAA_1"
					style="width: 93%; height: 26px; padding-top: 0px; font-size: 16px"></td>
				<td style="width:33%;padding-right:5px;">(B)<input type="text" id="BBB_1"
					style="width: 93%; height: 26px; padding-top: 0px; font-size: 16px"></td>
				<td style="width:33%;padding-right:5px;">(C)<input type="text" id="CCC_1"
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
  
		var dragId = ""; //최초로 드래그를 시도하려는 객체 id 저장
		var tagId = ""; //변경될 객체 id 저장
		var beaforeX; //최초 객체 x 좌표값 저장
		var beaforeY; //최초 객체 y 좌표값 저장
		var afterX; //변경될 객체 x 좌표값 저장
		var afterY; //변경될 객체 y 좌표값 저장
		
  window.onload = function() {
  
	/* 터치 이벤트 감시 위한 객체 등록 및 이벤트 등록 실시 */
	var container_1 = document.getElementById('container_1');
	
	document.body.addEventListener("touchstart", function(e){ if (e.target.nodeName == container_1) { e.preventDefault(); } }, false);
	document.body.addEventListener("touchend", function(e){ if (e.target.nodeName == container_1) { e.preventDefault(); } }, false);
	document.body.addEventListener("touchmove", function(e){ if (e.target.nodeName == container_1) { e.preventDefault(); } }, false);
	
	var container_2 = document.getElementById('container_2');
	var container_3 = document.getElementById('container_3');
	var container_4 = document.getElementById('container_4');
	var container_5 = document.getElementById('container_5');
	var container_6 = document.getElementById('container_6');
	var container_7 = document.getElementById('container_7');
	var container_8 = document.getElementById('container_8');
	
	if ( document.getElementById('container_9') != undefined ) {
		var container_9 = document.getElementById('container_9');
		container_9.addEventListener("touchmove", handleMove, false);	
		container_9.addEventListener("touchend", handleEnd, false);	
	}
	
	

	
			
	/* 터치 이벤트 등록 */
	container_1.addEventListener("touchmove", handleMove,false);
	container_1.addEventListener("touchend", handleEnd, false);
			
	container_2.addEventListener("touchmove", handleMove,false);			
	container_2.addEventListener("touchend", handleEnd, false);
			
	container_3.addEventListener("touchmove", handleMove,false);			
	container_3.addEventListener("touchend", handleEnd, false);
			
	container_4.addEventListener("touchmove", handleMove,false);			
	container_4.addEventListener("touchend", handleEnd, false);
			
	container_5.addEventListener("touchmove", handleMove,false);			
	container_5.addEventListener("touchend", handleEnd, false);
						
	container_6.addEventListener("touchmove", handleMove,false);			
	container_6.addEventListener("touchend", handleEnd, false);	


	container_7.addEventListener("touchmove", handleMove, false);	
	container_7.addEventListener("touchend", handleEnd, false);	

	container_8.addEventListener("touchmove", handleMove, false);	
	container_8.addEventListener("touchend", handleEnd, false);	

		
									
	/* 터치 이동 이벤트 발생 */
	function handleMove(evt) {
		/* 선택한 div id 값 확인 */				
		dragId = evt.targetTouches[0].target.id;
				
		/* 투명도 조절 실시 */
		document.getElementById(dragId).style.opacity = '0.5';
				
		/* 시작 좌표값 확인 */
		beaforeX = $(this).scrollLeft();
		beaforeY = $(this).scrollTop();		

			
	}
			
	/* 터치 종료 이벤트 발생 */
	function handleEnd(evt) {									
		/* 종료 좌표값 확인 */				
		var divX = evt.changedTouches[0].clientX;
		var divY = evt.changedTouches[0].clientY;								
				
		/* 강제로 특정 좌표값 클릭 이벤트 발생 수행 */
		dropClick(divX, divY);
	}						
};


/*=================== [공통 단 처리] ===================*/
		/* 특정 좌표에 위치한 객체 강제로 클릭 이벤트 발생 수행 */
		function dropClick(x, y){
			var evt = document.createEvent("MouseEvents");
			evt.initMouseEvent("click", true, true, window, 0,0,0,0,0, false, false, false, 0, null);
			var cb = document.elementFromPoint(x, y);
			cb.dispatchEvent(evt);
		}
		
		/* jquery 현재 클릭된 객체 id 값 얻어오기 : 상시 대기 */		
		$(document).ready(function(){ 
			$('body').click(function(e){
				// 클릭 이벤트가 발생 한 객체 id 저장
				tagId = e.target.getAttribute('id');				
				
				// 드래그 앤 드롭으로 이벤트가 발생한 것인 지 확인
				if(dragId.length > 0 && tagId.length > 0){
					select_change(dragId, tagId);
				}
				// 일반 클릭 이벤트가 발생한 경우 처리
				else {
					//alert("보기 및 예시 부분만 클릭하세요");
				}
			});
		});	
		
		
		/* 드래그 앤 드롭 교체 작업 실시 */
		function select_change(drag, drop){
			/* null 값이 아닐 경우 */
			if(drag.length > 0 && drop.length > 0){								
				/* 선택된 태그 id 확인 [drag : 최초 선택 객체] [drop : 변경될 객체] */
				console.log("drag : " + drag);
				console.log("drop : " + drop);
				
				/* 불필요한 태그 포함 시 종료 실시 */
				if(drag == 'content_container' || drop == 'content_container'){
					return;
				}
				
				/* 특정 태그 css 속성값 얻어오기 */
				/*
				var dragBackgroundColor = $('#'+drag).css("background-color");
				var dropBackgroundColor = $('#'+drop).css("background-color");				
				console.log("drag [BackgroundColor] [Jquery] : " + dragBackgroundColor);
				console.log("drop [BackgroundColor] [Jquery] : " + dropBackgroundColor);
				*/
				
				var dragId = document.getElementById(drag);
				var dropId = document.getElementById(drop);
				var dragBackgroundColor = window.getComputedStyle(dragId).backgroundColor;
				var dropBackgroundColor = window.getComputedStyle(dropId).backgroundColor;
				console.log("drag [BackgroundColor] [JS] : " + dragBackgroundColor);
				console.log("drop [BackgroundColor] [JS] : " + dropBackgroundColor);
				
				/* 특정 태그 속성 값 교체 실시 */
				//document.getElementById(drag).style.backgroundColor = dropBackgroundColor;
				//document.getElementById(drop).style.backgroundColor = dragBackgroundColor;
				
				
				document.getElementById(drop).innerText = document.getElementById(drag).innerText;
				document.getElementById(drop).color = "#333333";
				
				/* 투명도 조절 실시 */
				document.getElementById(drag).style.opacity = '1';
				
				document.getElementById("AAA_1").value = document.getElementById("AAA").innerText;
				document.getElementById("BBB_1").value = document.getElementById("BBB").innerText;
				document.getElementById("CCC_1").value = document.getElementById("CCC").innerText;
			}
		};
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
<script>

    var _content = document.getElementById("Content");

    const draggables = document.querySelectorAll(".draggable");
    const containers = document.querySelectorAll(".container2");

    draggables.forEach(draggable => {
      draggable.addEventListener("dragstart", () => {
        draggable.classList.add("dragging");
      });

      draggable.addEventListener("dragend", () => {
        draggable.classList.remove("dragging");


        document.getElementById("AAA_1").value = document.getElementById("AAA").innerText;
        document.getElementById("BBB_1").value = document.getElementById("BBB").innerText;
        document.getElementById("CCC_1").value = document.getElementById("CCC").innerText;
      });
    });

    containers.forEach(container => {
      container.addEventListener("dragover", e => {
        e.preventDefault();
        const afterElement = getDragAfterElement(container, e.clientX);
        const draggable = document.querySelector(".dragging");
        if (afterElement === undefined) {
          container.appendChild(draggable);
        } else {
          container.insertBefore(draggable, afterElement);
        }
      });
    });

    function getDragAfterElement(container, x) {
      const draggableElements = [
        ...container.querySelectorAll(".draggable:not(.dragging)"),
      ];

      return draggableElements.reduce(
        (closest, child) => {
          const box = child.getBoundingClientRect();
          const offset = x - box.left - box.width / 2;




          if (offset < 0 && offset > closest.offset) {
            return { offset: offset, element: child };

          } else {


            return closest;
          }
        },
        { offset: Number.NEGATIVE_INFINITY },



      ).element;



    }
  </script>


<jsp:include page="/WEB-INF/jsp/khqs/testftr.jsp" />