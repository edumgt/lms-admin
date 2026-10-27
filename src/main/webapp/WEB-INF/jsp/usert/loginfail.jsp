<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html class=" ">
<head>

<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<title>KH영어학원</title>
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

<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - START -->
<link href="assets/plugins/icheck/skins/square/orange.css"
	rel="stylesheet" type="text/css" media="screen" />
<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - END -->


<!-- CORE CSS TEMPLATE - START -->
<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/responsive.css" rel="stylesheet" type="text/css" />
<link href="assets/css/ui-modern.css" rel="stylesheet" type="text/css" />
<script src="assets/js/ui-modern.js" defer></script>


<style>
.bg {
  /* The image used */
  background-image: url("/images/bg.jpg");

  /* Full height */
  height: 1100px;
  

  /* Center and scale the image nicely */
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
  
}
</style>

</head>

<body>




	<div class="login-wrapper bg">
		<div id="login"
			class="login loginpage col-lg-offset-4 col-lg-4 col-md-offset-4 col-md-4"
			style="border-radius:6px;background-color:#fff;padding:12px"
			>

			<form name="loginform" id="loginform" action="login" method="post" autocomplete="off">
				
				<p style="border:1px solid #ee0000;padding:10px;text-align:center;color:#ee0000">
					회원정보가 없거나, 권한문제로 로그인에 실패하였습니다.
				</p>
				
				
				<p>
					<label for="user_login" style="color: #333">아이디<br /> <input
						type="text" name="userid" id="user_login" class="input" value=""
						size="30" maxlength="30" placeholder="아이디" /></label>
				</p>
				<p>
					<label for="user_pass" style="color: #333">비번<br /> <input
						type="password" name="userpw" id="user_pass" class="input"
						value="" size="30" maxlength="30" placeholder="비번" /></label>
				</p>




				<p class="submit">
					<input type="submit" name="wp-submit" id="wp-submit"
						class="btn btn-primary btn-block" value="로그인" />
				</p>




			</form>


			<script>
				function login() {
					if (document.loginform.userid.value == ''
							|| document.loginform.userpw.value == '') {
						alert("아이디/비번 입력 바랍니다.");
					} else {
						document.loginform.action = "login";
						document.loginform.submit();
					}

				}
			</script>




		</div>
	</div>





	<!-- LOAD FILES AT PAGE END FOR FASTER LOADING -->


	<!-- CORE JS FRAMEWORK - START -->
	<script src="assets/js/jquery-1.11.2.min.js" type="text/javascript"></script>
	<script src="assets/js/jquery.easing.min.js" type="text/javascript"></script>
	<script src="assets/plugins/bootstrap/js/bootstrap.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/pace/pace.min.js" type="text/javascript"></script>
	<script src="assets/plugins/perfect-scrollbar/perfect-scrollbar.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/viewport/viewportchecker.js"
		type="text/javascript"></script>
	<!-- CORE JS FRAMEWORK - END -->


	<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - START -->
	<script src="assets/plugins/icheck/icheck.min.js"
		type="text/javascript"></script>
	<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - END -->


	<!-- CORE TEMPLATE JS - START -->
	<script src="assets/js/scripts.js" type="text/javascript"></script>
	<!-- END CORE TEMPLATE JS - END -->



</body>
</html>

