<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<title>Learning Management System</title>
<meta name="viewport"
	content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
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
<link href="assets/plugins/datepicker/css/datepicker.css"
	rel="stylesheet" type="text/css" media="screen" />

	
<link href="assets/plugins/calendar/fullcalendar.css" rel="stylesheet"
	type="text/css" media="screen" />
	
<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/responsive.css" rel="stylesheet" type="text/css" />
<link rel="stylesheet" href="https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/static/pretendard.min.css" />

<link href="assets/plugins/icheck/skins/minimal/minimal.css"
	rel="stylesheet" type="text/css" media="screen" />
<link href="assets/plugins/icheck/skins/all.css" rel="stylesheet"
	type="text/css" media="screen">
<link href="assets/css/edumgt.css" rel="stylesheet" type="text/css" />
<link href="assets/css/ui-modern.css" rel="stylesheet" type="text/css" />
<script src="assets/js/ui-modern.js" defer></script>
</head>
<c:if test="${empty sessionScope.USERID}">
	<script>
		function goLoginChkSession() {
			alert("로그인 정보가 유실되어 되어 로그인 합니다.");
			document.location.href = "login";
		}
		goLoginChkSession();
	</script>
</c:if>

<body style="font-family: 'Pretendard', 'Nanum Gothic', sans-serif;">

	<div class='page-topbar '>

		<style>
			/* 햄버거로 사이드바를 접으면(60px) 로고는 아이콘만 표시 */
			.page-topbar .logo-area .logo-icon { display: none; }
			.page-topbar.sidebar_shift .logo-area { background: #ffffff; text-align: center; }
			.page-topbar.sidebar_shift .logo-area .logo-full { display: none; }
			.page-topbar.sidebar_shift .logo-area .logo-icon { display: inline-block; }
		</style>
		<div class='logo-area' style="padding: 10px">
			<img class="logo-full" src="/images/ai-lms-logo.svg" alt="AI LMS" style="height: 40px; width: auto;">
			<img class="logo-icon" src="/images/ai-lms-icon.svg" alt="AI LMS" style="height: 40px; width: 40px;">
		</div>
		<div class='quick-area'>
			<div class='pull-left'>
				<ul class="info-menu left-links list-inline list-unstyled">
					<li class="sidebar-toggle-wrap"><a href="#"
						data-toggle="sidebar" class="sidebar_toggle"> <i
							class="fa fa-bars" style="font-size: 18px"></i>
					</a></li>
				</ul>
			</div>
			<div class='pull-right'>
				<ul class="info-menu right-links list-inline list-unstyled">
					<li class="profile"><a href="#" data-toggle="dropdown"
						class="toggle"> <span>${sessionScope.USERID} [${sessionScope.USERTYPE}] <i class="fa fa-angle-down"></i></span>
					</a>
						<ul class="dropdown-menu profile animated fadeIn">


							<li class="last"><a href="logout"> <i class="fa fa-lock"></i>
									Logout
							</a></li>
						</ul></li>
					<li class="chat-toggle-wrapper" style="padding-right: 20px">
						&nbsp;&nbsp;&nbsp;</li>
				</ul>
			</div>
		</div>

	</div>