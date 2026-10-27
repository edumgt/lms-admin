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
					<span id="time">시험결과</span>
				</li>

				<li
					style="float: left; padding-top: 5px; color: #ee0000; width: 100%; text-align: right; font-size: 20px; margin-top: -25px">


					<span id="pancont"
					style="width: 90px; height: 25px; color: #ef8536; padding: 8px; border-radius: 5px; cursor: pointer;"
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

										<div id="qstn${listview.qstn}" class="qstn${listview.qstn}"
											style="position: relative; border-bottom: 1px solid #888; padding-bottom: 25px; margin-bottom: 20px">

											<img src="/admin/data/testimg/${listview.qfile}"
												style="margin: 0 0 0 0; padding: 0 0 0 0; width: 100%">

											<p
												style="top: 0px; left: 0px; position: absolute; padding-top: 2px; text-align: center; border-radius: 20px; width: 29px; height: 25px; color: #fff; background-color: #3A6B35; font-size: 14px">${status.index+1}번</p>




											<br>
											<p
												style="padding-top: 5px; text-align: center; border-radius: 5px; width: 60px; height: 30px; color: #fff; background-color: #555; font-size: 14px">해설</p>

											<img src="/admin/data/testimg/${listview.upfile_name}"
												style="border: 1px solid #f1f1f1; margin-top: -15px; padding: 0 0 0 0; width: 100%">



										</div>


									</c:forEach>
								</div>


							</li>



							<li id="examright"
								style="display: none; OVERFLOW-X: hidden; OVERFLOW-Y: auto; 
								margin: 0 0 0 0; padding: 0 0 0 0; 
								float: left;
								position: fixed;right:20px;top:50px;
								">

								<div style="text-align: right;padding: 0 0 0 0;">

									<table class="table" style="padding: 0 0 0 0;border-bottom:1px solid #365c69">
										<tr>
											<th
												style="background-color: #365c69; color: #fff; text-align: center; width: 10px">#</th>
											<th
												style="background-color: #365c69; color: #fff; text-align: center; width: *"
												colspan="5">답안</th>
										</tr>

										<c:forEach var="listview" items="${listview}"
											varStatus="status">

											<tr>


												<td
													style="background-color: #e1e1e1; color: #ee2222; padding-top: 15px; padding-bottom: 3px; text-align: center">

													<span style="font-size: 14px"> <c:if
															test="${listview.jumsu eq '0'}">
															<img src="/images/x.png" style="width: 32px">
															<a style="margin-top: -26px; margin-left: -20px"
																href="javascript:gotop('qstn${listview.qstn}')">${status.index+1}</a>
														</c:if> <c:if test="${listview.jumsu ne '0'}">
															<img src="/images/o.png" style="width: 32px">
															<a style="margin-top: -26px; margin-left: -20px"
																href="javascript:gotop('qstn${listview.qstn}')">${status.index+1}</a>
														</c:if>
												</span> <input type="hidden" id="q${listview.qstn}"
													name="q${listview.qstn}" value="${listview.answer}">


												</td>

												<td
													style="font-size: 14px; background-color: #fff; color: #ef8536; padding: 3px; text-align: center"><input
													type="radio"
													<c:set var="no1" value="${listview.qstn}||1" />
													<c:if test='${listview.edumgtsolutionanshidden eq no1}'>checked</c:if>
													id="${listview.qstn}||1" name="${listview.qstn}" value="1">
													<label for="${listview.qstn}||1">1 <c:if
															test="${listview.answer eq '1'}">
															<span
																style='color: #ee0000; font-weight: 500; font-size: 12px'>정답</span>
														</c:if>


												</label></td>

												<td
													style="font-size: 14px; background-color: #fff; color: #ef8536; padding: 3px; text-align: center">
													<input type="radio"
													<c:set var="no2" value="${listview.qstn}||2" />
													<c:if test='${listview.edumgtsolutionanshidden eq no2}'>checked</c:if>
													id="${listview.qstn}||2" name="${listview.qstn}" value="2">
													<label for="${listview.qstn}||2">2 <c:if
															test="${listview.answer eq '2'}">
															<span
																style='color: #ee0000; font-weight: 500; font-size: 12px'>정답</span>
														</c:if>

												</label>
												</td>

												<td
													style="font-size: 14px; background-color: #fff; color: #ef8536; padding: 3px; text-align: center">
													<input type="radio"
													<c:set var="no3" value="${listview.qstn}||3" />
													<c:if test='${listview.edumgtsolutionanshidden eq no3}'>checked</c:if>
													id="${listview.qstn}||3" name="${listview.qstn}" value="3"><label
													for="${listview.qstn}||3">3 <c:if
															test="${listview.answer eq '3'}">
															<span
																style='color: #ee0000; font-weight: 500; font-size: 12px'>정답</span>
														</c:if>

												</label>
												</td>

												<td
													style="font-size: 14px; background-color: #fff; color: #ef8536; padding: 3px; text-align: center">
													<input type="radio"
													<c:set var="no4" value="${listview.qstn}||4" />
													<c:if test='${listview.edumgtsolutionanshidden eq no4}'>checked</c:if>
													id="${listview.qstn}||4" name="${listview.qstn}" value="4"><label
													for="${listview.qstn}||4">4 <c:if
															test="${listview.answer eq '4'}">
															<span
																style='color: #ee0000; font-weight: 500; font-size: 12px'>정답</span>
														</c:if>

												</label>
												</td>
												<td
													style="font-size: 14px; background-color: #fff; color: #ef8536; padding: 3px; text-align: center">
													<input type="radio"
													<c:set var="no5" value="${listview.qstn}||5" />
													<c:if test='${listview.edumgtsolutionanshidden eq no5}'>checked</c:if>
													id="${listview.qstn}||5" name="${listview.qstn}" value="5"><label
													for="${listview.qstn}||5">5 <c:if
															test="${listview.answer eq '5'}">
															<span
																style='color: #ee0000; font-weight: 500; font-size: 12px'>정답</span>
														</c:if>

												</label>
												</td>
											</tr>
										</c:forEach>

									</table>

								</div>

							</li>

						</ul>


					</div>

					<div>&nbsp;</div>


				</div>

				<div style="position: fixed; right: 20px; bottom: 40px">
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
		
			document.getElementById("examleft").style.width="100%";
			document.getElementById("examright").style.width="90%";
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



	<div
		style="position: fixed; left: 0px; bottom: 0px; height: 34px; width: 100%; z-index: 9999; color: #fff; 
		background-color: #365c69; padding: 5px; text-align: center">
		<a href="/nurse/myleclist2" style="color: #fff;">MyPage</a>
	</div>


	<iframe src="" id="_hid_edumgt_" name="_hid_edumgt_"
		style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>




</body>

</html>