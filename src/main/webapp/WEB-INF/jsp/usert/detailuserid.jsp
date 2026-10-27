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
<link
	href="assets/plugins/bootstrap3-wysihtml5/css/bootstrap3-wysihtml5.min.css"
	rel="stylesheet" type="text/css" media="screen" />
<link href="assets/plugins/calendar/fullcalendar.css" rel="stylesheet"
	type="text/css" media="screen" />
<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/responsive.css" rel="stylesheet" type="text/css" />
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

<!-- BEGIN BODY -->
<body >
	<div style="padding:10px;background-color:#fff">


			<table id="customers">



				<tr>

					<td class="tdl" style="width: 15%">회원명</td>
					<td style="width: 35%"><input name="username" type="text"
						value="${cvo.username}" class="form-control" style="width: 180px"></td>

					<td class="tdl" style="width: 15%">연락처</td>

					<td style="width: 35%"><input name="mobile" type="text"
						value="${cvo.mobile}" class="form-control" style="width: 180px"
						maxlength="11"
						onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>
				</tr>
				<tr>

					<td class="tdl" style="width: 15%">아이디</td>
					<td style="width: 35%">${cvo.userid}</td>

					<td class="tdl" style="width: 15%">비번</td>

					<td style="width: 35%"><input name="userpw" type="password"
						value="" placeholder="변경 시에만 입력" style="height: 30px; width: 180px"></td>

				</tr>

				<tr>

					<td class="tdl" style="width: 15%">이메일</td>
					<td style="width: 35%"><input name="email" type="text"
						value="${cvo.email}" class="form-control" style="width: 180px"></td>

					<td class="tdl" style="width: 15%">생년월일(YYYYMMDD)</td>

					<td style="width: 35%"><input name="birthyyyymmdd" type="text"
						value="${cvo.birthyyyymmdd}" class="form-control"
						style="width: 180px" maxlength="8"
						onKeyup="this.value=this.value.replace(/[^0-9]/g,'');"></td>

				</tr>


				<tr>

					<td class="tdl" style="width: 15%">닉네임</td>
					<td style="width: 35%">${cvo.nickname}</td>

					<td class="tdl" style="width: 15%">소속사</td>
					<td style="width: 35%"><select name="etcgoid"
						style="width: 200px; height: 35px; padding: 5px; padding-bottom: 10px; font-size: 13px">
							<option value="">::선택::</option>
							<c:forEach var="seletc" items="${seletc}" varStatus="status">
								<option value="${seletc.sn}"
									<c:if test="${cvo.etcgoid eq seletc.sn}">selected</c:if>>${seletc.elsname}</option>
							</c:forEach>

					</select></td>

				</tr>


				<tr>

					<td class="tdl" style="width: 15%">탈퇴여부</td>
					<td style="width: 35%"><c:if
							test="${fn:indexOf(cvo.signout, '탈퇴') != -1}">
												
												탈퇴회원 : ${cvo.signoutreason}
												</c:if> <c:if test="${fn:indexOf(cvo.signout, '탈퇴') == -1}">
												-
												</c:if></td>

					<td class="tdl" style="width: 15%">프로필이미지</td>
					<td style="width: 35%">${cvo.nickimg}</td>

				</tr>




				<tr>

					<td class="tdl" style="width: 15%">관심분야</td>
					<td style="width: 35%"><c:forEach var="listview"
							items="${listview}" varStatus="status">
${listview.ucodeid} / ${listview.code1} / ${listview.code2} / ${listview.code3} / ${listview.codename} <br>
						</c:forEach></td>



					<td class="tdl" style="width: 15%">보유마일리지</td>
					<td style="width: 35%">${cvo.mile}</td>

				</tr>



			</table>

			<div
				style="padding: 5px; margin-top: 15px; margin-bottom: 5px; width: 200px; text-align: left; font-size: 15px;">+
				수강강좌 내역</div>

			<table id="customers">

				<tr>

					<td class="tdl" style="width: 25%">과정명</td>
					<td class="tdl" style="width: 25%">수강신청일</td>
					<td class="tdl" style="width: *">진도율</td>


				</tr>


				<c:set var="leccnt" value="0" />
				<c:forEach var="suclist" items="${suclist}" varStatus="status">
					<c:set var="leccnt" value="${leccnt + 1}" />


					<tr>

						<td style="width: 25%; text-align: center">${suclist.title}</td>
						<td style="width: 25%; text-align: center">${suclist.wdate}</td>
						<td style="text-align: left"><span class='text-muted'>총
								${suclist.runtime} 분 중 ${suclist.studtime} 분 수강 /
								${suclist.progressbar}% </span>
							<div class="progress">
								<div class="progress-bar progress-bar-primary"
									role="progressbar" aria-valuenow='${suclist.progressbar}%'
									aria-valuemin="0" aria-valuemax="100"
									style="width: ${suclist.progressbar}%"></div>
							</div></td>

					</tr>

				</c:forEach>





			</table>




		</div>
	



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
	<!-- CORE JS FRAMEWORK - END -->


	<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - START -->
	<script src="assets/plugins/datepicker/js/datepicker.js"
		type="text/javascript"></script>
	<script src="assets/plugins/inputmask/jquery.inputmask.bundle.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/autonumeric/autoNumeric.js"
		type="text/javascript"></script>



	<script
		src="assets/plugins/bootstrap3-wysihtml5/js/bootstrap3-wysihtml5.all.js"
		type="text/javascript"></script>
	<script
		src="assets/plugins/bootstrap3-wysihtml5/locales/bootstrap-wysihtml5.ko-KR.js"
		type="text/javascript"></script>
	<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - END -->


	<!-- CORE TEMPLATE JS - START -->
	<script src="assets/js/scripts.js" type="text/javascript"></script>
	<!-- END CORE TEMPLATE JS - END -->






</body>

</html>
