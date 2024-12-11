<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/khqs/testhdr.jsp" />

<!-- Q8 -->

<div
	style="line-height: 24px; padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #333; 
	font-weight: 500; text-align: left; height: 340px; background-color: #fcfcfc;overflow:auto;">
	${khqsvo.qstsubject}</div>

<div style="background-color:#fff;padding:3px">
<div class="container2" id="condata" style="width:99%">${khqsvo.qstword}</div>
</div>

<div
	style="padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #222; font-weight: 600;">
	<div style="margin: 5px">아래의 입력 문장 중 틀린 부분을 바르게 고치세요.</div>
	<input type="text" id="AAA_1"
		style="width: 99%; height: 33px; padding: 5px; font-size: 15px">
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
	var container_9 = document.getElementById('container_9');
	var container_10 = document.getElementById('container_10');
	
	
	
	if ( document.getElementById('container_11') != undefined ) {
		var container_11 = document.getElementById('container_11');
		container_11.addEventListener("touchmove", handleMove, false);	
		container_11.addEventListener("touchend", handleEnd, false);	
	}
	
	if ( document.getElementById('container_12') != undefined ) {
		var container_12 = document.getElementById('container_12');
		container_12.addEventListener("touchmove", handleMove, false);	
		container_12.addEventListener("touchend", handleEnd, false);	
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

	container_9.addEventListener("touchmove", handleMove, false);	
	container_9.addEventListener("touchend", handleEnd, false);	

	container_10.addEventListener("touchmove", handleMove, false);	
	container_10.addEventListener("touchend", handleEnd, false);	

	
									
	/* 터치 이동 이벤트 발생 */
	function handleMove(evt) {
		/* 선택한 div id 값 확인 */				
		dragId = evt.targetTouches[0].target.id;
				
		/* 투명도 조절 실시 */
		document.getElementById(dragId).style.opacity = '0.2';
				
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
					//alert(tagId);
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
				
				
				var dragId = document.getElementById(drag);
				var dropId = document.getElementById(drop);
				var dragBackgroundColor = window.getComputedStyle(dragId).backgroundColor;
				var dropBackgroundColor = window.getComputedStyle(dropId).backgroundColor;
				console.log("drag [BackgroundColor] [JS] : " + dragBackgroundColor);
				console.log("drop [BackgroundColor] [JS] : " + dropBackgroundColor);
				
				/* 특정 태그 속성 값 교체 실시 */
				//document.getElementById(drag).style.backgroundColor = dropBackgroundColor;
				//document.getElementById(drop).style.backgroundColor = dragBackgroundColor;
				
				var tmp1 = document.getElementById(drag).innerText;
				var tmp2 = document.getElementById(drop).innerText;
				
				
				if ( document.getElementById(drop) != document.getElementById("condata") ) {
					document.getElementById(drag).innerText = tmp2;
					document.getElementById(drop).innerText = tmp1;
				}
				
				/* 투명도 조절 실시 */
				document.getElementById(drag).style.opacity = '1';
				document.getElementById("AAA_1").value = document.getElementById("condata").innerText;
			}
		};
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

        document.getElementById("AAA_1").value = document.getElementById("condata").innerText;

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