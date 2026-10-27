<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<!DOCTYPE html>
<html class=" ">

<head>

<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<title>Learning Management System</title>
<meta name="viewport"
	content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />

<!-- CORE CSS FRAMEWORK - START -->
<link href="assets/plugins/pace/pace-theme-flash.css" rel="stylesheet"
	type="text/css" media="screen" />
<link href="assets/plugins/bootstrap/css/bootstrap.min.css"
	rel="stylesheet" type="text/css" />
<link href="assets/plugins/bootstrap/css/bootstrap-theme.min.css"
	rel="stylesheet" type="text/css" />
<link href="assets/fonts/font-awesome/css/font-awesome.css"
	rel="stylesheet" type="text/css" />
<link href="assets/css/animate.min.css" rel="stylesheet" type="text/css" />
<link href="assets/plugins/perfect-scrollbar/perfect-scrollbar.css"
	rel="stylesheet" type="text/css" />

<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/responsive.css" rel="stylesheet" type="text/css" />

<link href="assets/plugins/icheck/skins/minimal/minimal.css"
	rel="stylesheet" type="text/css" media="screen" />
<link href="assets/plugins/icheck/skins/all.css" rel="stylesheet"
	type="text/css" media="screen">

<!-- CORE CSS TEMPLATE - END -->
<link href="assets/css/edumgt.css" rel="stylesheet" type="text/css" />
<link href="assets/css/ui-modern.css" rel="stylesheet" type="text/css" />
<script src="assets/js/ui-modern.js" defer></script>

</head>
<!-- END HEAD -->



<body style="background: #CBD18F;">

	<div class="page-container row-fluid">

		<div class="col-lg-12">

			<ul style="list-style: none; margin: 0; padding: 0;">
				<li
					style="float: left; padding-top: 10px; color: #ee0000; width: 100%; text-align: left; font-size: 18px;">
					<span id="time">${settime}:00</span> 후에 자동 제출됩니다.
				</li>

				<li
					style="float: left; padding-top: 5px; color: #ee0000; width: 100%; text-align: right; font-size: 20px; margin-top: -25px">


				</li>
			</ul>

		</div>

		<div style="height: 30px">&nbsp;</div>

	</div>

	<div class="col-lg-12">
		<section class="box ">

			<div class="content-body">
				<div class="row" style="padding-bottom: 10px">
					<div class="col-md-12 col-sm-12 col-xs-12"
						style="padding: 0 0 0 0;">

						<ul id="examul" class="examul"
							style="list-style: none; margin: 0; padding: 0;">

							<li class="examleft" id="examleft"
								style="margin: 0 0 0 0; padding: 0 0 0 0; border: 0; float: left;">


								<div class="examdiv" id="examdiv" style="OVERFLOW-Y: auto;">
									<c:forEach var="listview" items="${listview}"
										varStatus="status">




										<div id="qstn${listview.idx}" class="qstn${listview.idx}"
											style="position: relative; border-bottom: 1px solid #efefef; padding-bottom: 10px;">

											<img src="/admin/data/testimg/${listview.title}"
												style="margin: 0 0 0 0; padding: 0 0 0 0; width: 100%">

											<p
												style="top: 0px; left: 0px; position: absolute; padding-top: 2px; text-align: center; border-radius: 20px; width: 29px; height: 25px; 
												
												color: #fff;background-color:#3A6B35;
												
												
												font-size: 14px">${status.index+1}번</p>

										</div>


									</c:forEach>
								</div>


							</li>



							<li id="examright"
								style="display: none; OVERFLOW-X: hidden; OVERFLOW-Y: auto; vertical-align: middle; background-color: #fff; font-size: 16px; color: #222; margin: 0 0 0 0; padding: 0 0 0 0; border: 0; float: left;">

								<div style="text-align: right">

									<table class="table">
										<tr>
											<th
												style="background-color: #515151; color: #fff; padding: 12px; text-align: center">#</th>
											<th
												style="background-color: #515151; color: #fff; padding: 12px; text-align: center"
												colspan="5">답안</th>
										</tr>

										<c:forEach var="listview" items="${listview}"
											varStatus="status">

											<tr>


												<td
													style="background-color: #e1e1e1; color: #ee2222; padding-top: 17px; padding-bottom: 6px; text-align: center">
													<span style="font-size: 20px"><a
														href="javascript:gotop('qstn${listview.idx}')">${status.index+1}</a></span>

													<input type="hidden" id="q${listview.idx}"
													name="q${listview.idx}" value="${listview.answer}">


												</td>

												<td
													style="font-size: 18px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center"><input
													type="radio"
													onclick="javascript:sendans('${listview.idx}||1')"
													id="${listview.idx}||1" name="${listview.idx}" value="1">
													<label for="${listview.idx}||1">1</label></td>

												<td
													style="font-size: 18px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
													<input type="radio"
													onclick="javascript:sendans('${listview.idx}||2')"
													id="${listview.idx}||2" name="${listview.idx}" value="2">
													<label for="${listview.idx}||2">2</label>
												</td>

												<td
													style="font-size: 18px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
													<input type="radio"
													onclick="javascript:sendans('${listview.idx}||3')"
													id="${listview.idx}||3" name="${listview.idx}" value="3"><label
													for="${listview.idx}||3">3</label>
												</td>

												<td
													style="font-size: 18px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
													<input type="radio"
													onclick="javascript:sendans('${listview.idx}||4')"
													id="${listview.idx}||4" name="${listview.idx}" value="4"><label
													for="${listview.idx}||4">4</label>
												</td>
												<td
													style="font-size: 18px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
													<input type="radio"
													onclick="javascript:sendans('${listview.idx}||5')"
													id="${listview.idx}||5" name="${listview.idx}" value="5"><label
													for="${listview.idx}||5">5</label>
												</td>
											</tr>




										</c:forEach>


										<tr>


											<td colspan="6" style="height: 50px; text-align: center">

												<input type="hidden" name="anscheck" id="anscheck" value="">
												<input type="button" value="제출하기"
												style="padding: 5px; height: 40px; width: 300px; color: #fff; 
												font-weight:700;border-radius:9px;
												background-color: #ef8536;border:1px solid #ef8536"
												onclick="subexam()"> <script>
												function subexam(){
													if ( document.getElementById("anscheck").value == "CHECK"){
														window.close();
													}else{
														alert("답안 작성 후 종료하시기 바랍니다.");
													}
												}
												</script>
											</td>
										</tr>

										<tr>
											<td colspan="6" style="border-top: 1px solid #999">&nbsp;</td>
										</tr>



									</table>

								</div>

							</li>

						</ul>


					</div>

					<div>&nbsp;</div>


				</div>
			</div>
		</section>



	</div>

	<div
		style="position: fixed; left: 0px; bottom: 40px; height: 55px; width: 100%; z-index: 9999; 
		background-color: #365c69; color: #fff; 
		padding: 5px; text-align: center">

		<table class="table">

			<tr>

				<td
					style="font-size: 22px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center"><input
					type="radio" onclick="javascript:sendans('1')" id="r" name=""
					value="1"></td>

				<td
					style="font-size: 22px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
					<input type="radio" onclick="javascript:sendans('2')" id="r"
					name="" value="2">
				</td>

				<td
					style="font-size: 22px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
					<input type="radio" onclick="javascript:sendans('3')" id="r"
					name="" value="3">
				</td>

				<td
					style="font-size: 22px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
					<input type="radio" onclick="javascript:sendans('4')" id="r"
					name="" value="4">
				</td>
				<td
					style="font-size: 22px; background-color: #fff; color: #ef8536; padding: 12px; text-align: center">
					<input type="radio" onclick="javascript:sendans('5')" id="r"
					name="" value="5">
				</td>
			</tr>

		</table>

	</div>

	<div
		style="position: fixed; left: 0px; bottom: 0px; height: 40px; width: 100%; z-index: 9999; 
		color:#fff;background-color:#ef8536; padding: 5px; text-align: center">

		<span style="padding-right: 160px; text-align: left;"><i
			class="fa fa-hand-o-left" aria-hidden="true" style="font-size: 25px"
			onclick="govw2('B')"></i></span> <a href="/nurse/myleclist2"
			style="color: #fff;">MyPage</a> <span
			style="padding-left: 160px; text-align: right;"><i
			class="fa fa-hand-o-right" aria-hidden="true" style="font-size: 25px"
			onclick="govw2('F')"></i></span>

	</div>





	<script>
	function fn_pancont(){
		
		if ( document.getElementById("examright").style.display == "none" ) {
		
			document.getElementById("examleft").style.width="30%";
			document.getElementById("examright").style.width="70%";
			document.getElementById("examright").style.display="block";
			
			document.getElementById("pancont").innerHTML="<i class='fa fa-times' aria-hidden='true' style='font-weight:900;font-size:22px;'></i>";
			document.getElementById("pancont2").innerHTML="<i class='fa fa-times' aria-hidden='true' style='font-weight:900;font-size:22px;'></i>";
		
		}else{
			
			document.getElementById("examleft").style.width="100%";
			document.getElementById("examright").style.width="0%";
			document.getElementById("examright").style.display="none";
			
			document.getElementById("pancont").innerHTML="<i class='fa fa-bars' aria-hidden='true' style='font-weight:900;font-size:22px;'></i>";
			document.getElementById("pancont2").innerHTML="<i class='fa fa-bars' aria-hidden='true' style='font-weight:900;font-size:22px;'></i>";
		}
		
	}
	
	</script>

	<form name="edumgtsolutionansform" target="_hid_edumgt_"
		action="edmsaveexam">
		<input type="hidden" name="edumgtsolutionanshidden"> <input
			type="hidden" name="examno" value="${svyno}"> <input
			type="hidden" name="jumsu" value="0"> <input type="hidden"
			name="userid" value="${userid}">

	</form>

	<script>
	
	
	
	function sendans(_val){
		
		document.edumgtsolutionansform.edumgtsolutionanshidden.value = _val;
		
		var tmp;
		tmp = "q"+_val.split("||")[0];
		
		var tmp1;
		tmp1 = _val.split("||")[1];
		
		if ( document.getElementById(tmp).value == tmp1 ) {
			document.edumgtsolutionansform.jumsu.value = "1";
		}else{
			document.edumgtsolutionansform.jumsu.value = "0";
		}
		
		document.getElementById("anscheck").value = "CHECK";
		
		
		document.edumgtsolutionansform.submit();
		
	}
	</script>
	<script>
	function startTimer(duration, display) {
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

	        if (--timer < 0) {
	            timer = duration;
	        }
	    }, 1000);
	    
	    
	}

	window.onload = function () {
	    var fiveMinutes = ${settime} * 60 * 1,
	        display = document.querySelector('#time');
	    startTimer(fiveMinutes, display);
	};
	</script>


	<script>
		function gotop(_a) {
			
			var window_scrollTop = $(window).scrollTop();
		    var examul_scrollTop = $('.examul').position().top;
		    var examleft_scrollTop = $('.examleft').position().top;
		    
		    var qstn = document.getElementById(_a);
		    var qstn_scrollTop = document.getElementById(_a).offsetTop;

			$(".examdiv").animate({scrollTop:qstn_scrollTop}, 1000);

			
		}
	</script>


	<script>
	var myIndex = 0;
	
	var myArray = [
		<c:forEach var="listview" items="${listview}" varStatus="status">
		"qstn${listview.idx}", 
		</c:forEach>
		"qstn99999"
		];
	</script>

	<script>
	
		function fn_hideqstn() {
			<c:forEach var="listview" items="${listview}" varStatus="status">
				document.getElementById("qstn${listview.idx}").style.display = "none";
			</c:forEach>
			
			for (var i in myArray) {
			//var tmp = myArray[i];
			//document.getElementById(tmp).style.display = "none";
			}
		
		}
		
		
		function fn_firstqstn(){
			fn_hideqstn();
			document.getElementById(myArray[myIndex]).style.display = "block";
			myIndex = 0;
		}
		
		
		fn_firstqstn();
	</script>
	
	<script>
	function govw2(_a){
		
		var modal = $("#myModal");
		
		if ( _a == "B") {
			
			if ( myIndex > 0) {
				
				myIndex = myIndex - 1;
				
			} 
		}
		
		if ( _a == "F") {
			
			if ( myIndex < myArray.length ) {
				
				myIndex = myIndex + 1;
				
			} 
		}
		
		fn_hideqstn();
		
		if ( myArray[myIndex] != "qstn99999" ) {
			document.getElementById(myArray[myIndex]).style.display = "block";
		} else {
			
			
			modal.modal('show');
			
		}
	}
	
	$('#modalCloseButton').click(function() {
		modal.modal('hide');
		window.location.href="/nurse/myleclist2";
	});
	
	</script>
	
	<script src="assets/js/jquery-1.11.2.min.js" type="text/javascript"></script>
	<script src="assets/js/jquery.form.js" type="text/javascript"></script>
	<script src="assets/js/jquery.easing.min.js" type="text/javascript"></script>
	<script src="assets/plugins/bootstrap/js/bootstrap.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/pace/pace.min.js" type="text/javascript"></script>
	<script src="assets/plugins/perfect-scrollbar/perfect-scrollbar.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/viewport/viewportchecker.js"
		type="text/javascript"></script>

	<script src="assets/js/scripts.js" type="text/javascript"></script>

	<iframe src="" id="_hid_edumgt_" name="_hid_edumgt_"
		style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>

<div id="qstn99999" style="display:none"></div>


<div class="modal" id="myModal" tabindex="-1" role="dialog"
	aria-labelledby="ultraModal-Label" aria-hidden="true">
	<div class="modal-dialog modal-side modal-bottom-right">
		<div class="modal-content">
			<div class="modal-header" style="background-color: #eee">
				<h5 class="modal-title" style="font-weight: 700; text-align: left">
				시험을 완료 하였습니다.
				</h5>
			</div>
			<div class="modal-body"
				style="font-weight: 700; text-align: center; height: 80px; padding-top: 20px">
				
			
			</div>

			<div class="img-loader"
				style="text-align: center; height: 50px; width: 100%; padding-bottom: 10px">

			</div>

			<div class="modal-footer">
				<button data-dismiss="modal" class="btn btn-primary" type="button"
					id="modalCloseButton">닫기</button>
			</div>
		</div>
	</div>
</div>
</body>

</html>