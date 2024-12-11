<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<!DOCTYPE html>
<html lang="ko-KR">
<head>
<meta http-equiv="content-type" content="text/html;charset=UTF-8" />
<meta charset="utf-8" />
<title>Learning Management System</title>
<meta name="viewport"
	content="user-scalable=no, initial-scale=1.0, maximum-scale=1.0, width=device-width, viewport-fit=cover" />

<style>
html, body {
	max-width: 100%;
	width: 100%;
	height: 100%;
	
	margin: 0px;
	paddng: 0px;
	font-size: 14px;
}
</style>

<style>
.draggable {
	padding: 3px;
	border-radius: 3px;
	margin-right: 8px;
	margin-left: 3px;
	margin-top: 3px;
	margin-bottom: 3px;
	cursor: move;
	background-color: #00010057;
	color: #f9fcfb;
	font-size: 14px;
	font-weight: 600;
	vertical-align: middle;
}

.clkspan {
	padding: 3px;
	border-radius: 3px;
	margin-right: 8px;
	margin-left: 3px;
	margin-top: 3px;
	margin-bottom: 3px;
	cursor: pointer;
	background-color: #00010057;
	color: #f9fcfb;
	font-size: 14px;
	font-weight: 600;
	vertical-align: middle;
}

.container2 {
	margin: 5px;
	margin-top: 10px;
	margin-bottom: 10px;
	padding: 5px;
	padding-top: 15px;
	padding-right: 0px;
	height: 60px;
	width: 100%;
	border: 1px solid #999;
	border-radius: 3px;
	background-color: #f1f1f1;
	vertical-align: middle;
	text-align: left;
	color: #fff;
	font-size: 16px;
	border-radius: 5px;
	vertical-align: middle;
}

.answer {
	border: 5px dotted #e2931d;
	width: 250px;
	padding-left: 40px;
	padding-right: 40px;
	padding-bottom: 10px;
	height: 20px;
	color: #e2931d;
	background-color: #f0e9c757;
	border-radius: 1px;
	vertical-align: middle;
}

.draggable.dragging {
	opacity: 0.3;
}
</style>

<link rel="stylesheet"
	href="https://use.fontawesome.com/releases/v5.7.0/css/all.css"
	integrity="sha384-lZN37f5QGtY3VHgisS14W3ExzMWZxybE1SJSEsQp9S+oqd12jhcu+A56Ebc1zFSJ"
	crossorigin="anonymous">

<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/css/bootstrap.min.css"
	integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm"
	crossorigin="anonymous">
<script src="https://code.jquery.com/jquery-3.2.1.slim.min.js"
	integrity="sha384-KJ3o2DKtIkvYIK3UENzmM7KCkRr/rE9/Qpg6aAZGJwFDMVNA/GpGFF93hXpG5KkN"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/popper.js@1.12.9/dist/umd/popper.min.js"
	integrity="sha384-ApNbgh9B+Y1QKtv3Rn7W3mgPxhU9K/ScQsAP7hUibX39j7fakFPskvXusvfa0b4Q"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/js/bootstrap.min.js"
	integrity="sha384-JZR6Spejh4U02d8jOt6vLEHfe/JQGiRRSQQxSfFWpi1MquVdAyjUar5+76PVCmYl"
	crossorigin="anonymous"></script>
</head>

<body style="overflow-y:auto;">

	<c:if test="${!empty khqsvo.title}">
		<div style="margin: 0px; margin-top: -5px;">
			<progress value="${step}" max="${mx}"
				style="width: 100%; padding: 0px;"></progress>
		</div>

		<div id="title_div"
			style="padding: 5px; border: 1px solid #ddd; font-size: 13px; color: #111; font-weight: 500;">${khqsvo.title}</div>
	</c:if>