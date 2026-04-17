<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!-- 한글 폰트: NanumGothic (Google Fonts CDN) - 캔버스 한글 깨짐 방지 -->
<style>
@font-face {
    font-family: 'NanumGothic';
    src: url('https://fonts.gstatic.com/s/nanumgothic/v23/PN_3Rut9vws5zB9YqrwCq7un.woff2') format('woff2');
    font-weight: 400;
    font-style: normal;
    font-display: swap;
}
</style>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<%
	pageContext.setAttribute("newLineChar", "\n");
%>
<form name="form1" method="post" enctype="multipart/form-data">
	<input type="hidden" name="hval" id="hval">
	<section id="main-content">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">첨삭 처리</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">
						<div class="row" id="pdfDiv" style="border:1px solid #ddd;padding:20px">
							<canvas width="970" height="1100" id="testcanvas"></canvas>
							<br>
							<div class="form-group">
								<button type="button" class="btn btn-orange"
									onclick="fn_chatgpt()">ChatGPT</button>
							</div>
							<br>
							<div
								style="width: 80%; border: 1px solid #888; padding: 5px; border-radius: 5px; font-size: 14px; height: 220px; overflow-x: hidden; overflow-y: auto;"
								id="ans">ChatGPT의견</div>
							
							<div>&nbsp;</div>
						</div>

						<div class="row">
							<div class="form-group">
								<button type="button" class="btn btn-purple" id="savePdf">PDF
									저장</button>

							</div>
						</div>
					</div>
			
				</section>
			</div>

		</section>
	</section>
</form>
<div id="hiddendata" style="display: none">${output}</div>
<textarea name="qstn" id="qstn" style="display: none"></textarea>
<script>
const ctx = document.getElementById("testcanvas").getContext("2d");
var canvas;
function init() {
canvas = document.getElementById("testcanvas");
							    
							    // NanumGothic: 한글이 포함된 캔버스 이미지를 캡쳐할 때 한글 깨짐 방지
							    ctx.font = '13pt NanumGothic';
							 
							    
							    canvas.addEventListener("mousemove", function (e) { move(e) }, false);
							    canvas.addEventListener("mousedown", function (e) { down(e) }, false);
							    canvas.addEventListener("mouseup", function (e) { up(e) }, false);
							    canvas.addEventListener("mouseout", function (e) { out(e) }, false);
							}
							 
							var startX=0, startY=0; 
							var drawing=false;
							function draw(curX, curY) {
								ctx.lineWidth = 1; 
								ctx.strokeStyle = "red";
								ctx.beginPath();
								ctx.moveTo(startX, startY);
								ctx.lineTo(curX, curY);
								ctx.stroke();
							}
							function down(e) {
							    startX = e.offsetX; startY = e.offsetY;
							    drawing = true;
							}
							function up(e) { drawing = false; }
							function move(e) {
							    if(!drawing) return; 
							    var curX = e.offsetX, curY = e.offsetY;
							    draw(curX, curY);
							    startX = curX; startY = curY;
							}
							function out(e) { drawing = false; }
							init();
							</script>
<script>
							
							
							
							function drawTextBox(ctx, text, x, y, fieldWidth, spacing) {
								  
								  
								  var line = "";
								  var fontSize = 19;
								  var currentY = y;
								  ctx.textBaseline = "top";
								  for(var i=0; i<text.length; i++) {
								    var tempLine = line + text[i];
								    var tempWidth = ctx.measureText(tempLine).width;
								 
								    if (tempWidth < fieldWidth && text[i] != '\n') {
								      line = tempLine;
								    }
								    else {
								      ctx.fillText(line, x, currentY);
								      if(text[i] != '\n') line = text[i];
								      else line = "";
								      currentY += fontSize * spacing;
								    }
								  }
								  
								  ctx.fillText(line, x, currentY);
								  ctx.rect(x + 10, y + 10, fieldWidth + 10, ( currentY - y + fontSize * spacing ) + 10 );
								  //ctx.stroke();
								}
							
							
// NanumGothic 폰트가 로딩된 후 캔버스에 한글 텍스트를 그려야 깨짐 없이 표시됨
document.fonts.load('13pt NanumGothic').then(function() {
    init();
    drawTextBox(ctx, document.getElementById("hiddendata").innerText.trim(), 10, 10, 920, 1.8);
    var sPos = document.getElementById("hiddendata").innerText.indexOf("작성하세요");
    var tmpTxt = document.getElementById("hiddendata").innerText.substr(sPos+7,document.getElementById("hiddendata").innerText.length);
    document.getElementById("qstn").value = tmpTxt;
});

<script>
	function fn_save() {
		document.form1.action = "qstnSaveDb";
		document.form1.target = "_hid_edumgt_";
		document.form1.submit();
	}
	function fn_chatgpt() {
		
		
		
		var qs =  document.getElementById("qstn").value;
		
		qs = qs.replace(/\r\n/ig, '');
        qs = qs.replace(/\\n/ig, '');
        qs = qs.replace(/\n/ig, '');
		

		
		const options = {
			method: 'POST',
			headers: {
				'content-type': 'application/json',
				'X-RapidAPI-Key': 'f4935b25f4msh7817f5dc76a9778p1692abjsn53d0a21449bc',
				'X-RapidAPI-Host': 'simple-chatgpt-api.p.rapidapi.com'
			},
			body: '{"question":"'+ qs + '"}'
		};

		
		fetch('https://simple-chatgpt-api.p.rapidapi.com/ask', options)
			 .then((response) => {
				
				return response.json();
			  })
			  .then((data) => {
				
				  document.getElementById("ans").innerHTML = data.answer;
				
			  })
			  .catch((error) => {console.error(error);});
		
		
		
	}
	
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

<script src="assets/js/html2canvas.js"></script>
<script src="assets/js/jspdf.min.js"></script>

<script>
$(document).ready(function() {
	$('#savePdf').click(function() { 
		
		
		$('#pdfDiv')[0].style.marginTop = "-750px";
		$('#pdfDiv')[0].style.paddingLeft = "370px";
		
	    html2canvas($('#pdfDiv')[0]).then(function(canvas) { 
		
	    var imgData = canvas.toDataURL('image/png');
		     
	    var imgWidth = 210; 
	    var pageHeight = imgWidth * 1.4;  
	    var imgHeight = canvas.height * imgWidth / canvas.width;
	    var heightLeft = imgHeight;
	    var margin = 10; 
	    var doc = new jsPDF('p', 'mm');
	    var position = 0;
	       
	    
	    doc.addImage(imgData, 'PNG', margin, position, imgWidth, imgHeight);
	    heightLeft -= pageHeight;
	         
	    
	    while (heightLeft >= 20) {
	        position = heightLeft - imgHeight;
	        doc.addPage();
	        doc.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight);
	        heightLeft -= pageHeight;
	    }
	 
	    
	    doc.save('file.pdf');
	    
	    $('#pdfDiv')[0].style.marginTop = "0px";
	    $('#pdfDiv')[0].style.paddingLeft = "0px";

		  
	});

	});
	
	
})
</script>
