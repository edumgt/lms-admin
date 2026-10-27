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
<!-- CORE CSS FRAMEWORK - END -->




<!-- CORE CSS TEMPLATE - START -->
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


					<span id="pancont"
					style="width: 90px; height: 25px; color: #ef8536; padding: 8px; border-radius: 5px; 
					cursor: pointer;"
					onclick="fn_pancont()"><i class="fa fa-bars"
						aria-hidden="true" style="font-weight: 900; font-size: 22px;"></i></span>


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
											style="
											position: relative;
											border-bottom: 1px solid #efefef; 
											padding-bottom: 10px;">
											
											<img src="/admin/data/testimg/${listview.title}"
												style="margin: 0 0 0 0; padding: 0 0 0 0; width: 100%">
												
											<p
											style="
											top:0px;
											left:0px;
											position: absolute;
											padding-top: 2px; text-align: center; border-radius: 20px; width: 29px; height: 25px; 
											
											color: #fff;background-color:#3A6B35;
											
											font-size: 14px">${status.index+1}번</p>
											
										</div>


									</c:forEach>
								</div>


							</li>



							<li id="examright"
								style="display: none; OVERFLOW-X: hidden; 
								OVERFLOW-Y: auto; vertical-align: middle; 
								background-color: #fff; font-size: 16px; color: #222; 
								margin: 0 0 0 0; 
								padding: 0 0 0 0; 
								border: 0; float: left; 
								position: fixed;right:20px;top:50px;
								">

								<div style="text-align: right">

									<table class="table">
										<tr>
											<th
												style="background-color: #365c69; color: #fff; padding: 13px; text-align: center">#</th>
											<th
												style="background-color: #365c69; color: #fff; padding: 13px; text-align: center"
												colspan="5">답안</th>
										</tr>

										<c:forEach var="listview" items="${listview}"
											varStatus="status">

											<tr>


												<td
													style="background-color: #e1e1e1; color: #ee2222; padding-top: 17px; padding-bottom: 6px; text-align: center">
													<span style="font-size: 20px">${status.index+1}</span>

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


				<div style="position: fixed; right: 20px; bottom: 20px">
					<span id="pancont2"
						style="width: 90px; height: 25px; color: #ef8536; padding: 8px; border-radius: 5px; cursor: pointer;"
						onclick="fn_pancont()"><i class="fa fa-bars"
						aria-hidden="true" style="font-weight: 900; font-size: 22px;"></i></span>
				</div>

			</div>
		</section>





	</div>






	<script>
	function fn_pancont(){
		
		if ( document.getElementById("examright").style.display == "none" ) {
		
			document.getElementById("examleft").style.width="60%";
			document.getElementById("examright").style.width="40%";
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

</body>

</html>