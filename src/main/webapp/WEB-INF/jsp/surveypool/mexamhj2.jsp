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




<body>

<script>
function winres() {
	window.resizeTo(990, 810);
}
winres();
</script>

	<div class="page-container row-fluid">

		<div class="col-lg-12">
			<section class="box ">

				<div class="content-body">
					<div class="row" style="padding-bottom: 20px">
						<div class="col-md-12 col-sm-12 col-xs-12" >



							<div class="contym3">
								<div id="clock" style="color: black;"></div>
							</div>
							
							
							
							
							<c:if test='${examyn eq "0"}'>
							<div class="contym2">
								시험제한시간(분): ${settime}분
							</div>
							
							<div style="padding:20px;text-align:center">
							<img src="/admin/testinfo.png" style="width:100%">
							</div>
							
							<div class="contym">
								<a href="mexamhj?svyno=${svyno}&idx=${idx}&userid=${userid}&settime=${settime}">시험보기</a>
							</div>
							</c:if>
							
							<c:if test='${examyn ne "0"}'>
							
							<div style="padding:25px;text-align:center">
							<img src="/admin/testradar.png" style="width:100%">
							</div>
							
							<div class="contym">
								<a href="mexamresulthj?svyno=${svyno}&idx=${idx}&userid=${userid}&settime=100">해설보기</a>
							</div>
							</c:if>


						</div>

						<div>&nbsp;</div>


					</div>
				</div>
			</section>
		</div>



	</div>



	<script>
  var target = document.getElementById("clock");

  function clock(){
    var date = new Date();
    target.innerHTML = date.toLocaleTimeString();
  }

  clock();
  setInterval(clock,1000);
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
	<!-- END CORE TEMPLATE JS - END -->




	<iframe src="" id="_hid_edumgt_" name="_hid_edumgt_"
		style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>




</body>

</html>