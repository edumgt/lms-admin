<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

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
<link
	href="assets/plugins/bootstrap3-wysihtml5/css/bootstrap3-wysihtml5.min.css"
	rel="stylesheet" type="text/css" media="screen" />
<link href="assets/plugins/calendar/fullcalendar.css" rel="stylesheet"
	type="text/css" media="screen" />
<link href="assets/css/style.css" rel="stylesheet" type="text/css" />
<link href="assets/css/responsive.css" rel="stylesheet" type="text/css" />

<link href="assets/plugins/icheck/skins/minimal/minimal.css"
	rel="stylesheet" type="text/css" media="screen" />
<link href="assets/plugins/icheck/skins/all.css" rel="stylesheet"
	type="text/css" media="screen">
<link href="assets/css/edumgt.css" rel="stylesheet" type="text/css" />
<link href="assets/css/ui-modern.css" rel="stylesheet" type="text/css" />
<script src="assets/js/ui-modern.js" defer></script>
</head>

<body
	style="font-family: 'Nanum Gothic'; padding: 18px; background-color: #fff;text-align:center">
	<div class='page-topbar ' style="text-align:center;padding:10px;margin-bottom:30px">

		<img src="/images/ai-lms-logo.svg" alt="AI LMS" style="width: 140px;">

	</div>
	
	<div style="margin:10px">&nbsp;</div>

	<div class="col-lg-12" style="margin-top: 30px">

		<div class="row" style="text-align:center">
			<div class="col-md-12 col-sm-12 col-xs-12">
				<table class="table"  style="border:1px solid #ccc;color:#333;font-weight:600">
					
						<tr>
							<th style="width: 10%;font-size:12px">이름</th>
							<th style="width: 35%;font-size:12px">시험명</th>
							<th style="width: 15%;font-size:12px">응시일</th>
							<th style="width: 8%;font-size:12px">점수</th>
							<th style="width: 8%;font-size:12px">순위</th>
							<th style="width: 8%;font-size:12px">최고점</th>
							<th style="width: 8%;font-size:12px">평균</th>
							<th style="width: 8%;font-size:12px">건수</th>
						</tr>
					

						<tr>
							<th>${splist.username}</th>
							<th>${splist.testname}</th>
							<th>${fn:substring(splist.wdate,0,10)}</th>
							<th>${splist.totalpoint}</th>
							<th>${splist.ranking}</th>
							<th>${splist.mxpoint}</th>
							<th><fmt:formatNumber type="number" pattern="0.0"
									value="${ ((splist.mxpoint*10) - ((splist.mxpoint*10)%1)) * (1/10)   } " />
							</th>
							<th>${splist.tcnt}</th>

						</tr>

					
				</table>

			</div>



		</div>

		<div class="row" style="text-align:center">
			<div class="col-md-12 col-sm-12 col-xs-12">
				<ul style="list-style: none; margin: 0; padding: 0;">
					<li
						style="margin:10px; padding:10px; border: 0; float: left;"><canvas
							id="bar-chartjs1" width="750" height="600"></canvas></li>

					<li
						style="margin:20px; padding:10px; border: 0; float: left;">

						<canvas id="marksChart" width="780" height="500"></canvas>

					</li>

				</ul>
			</div>
		</div>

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

	<script src="assets/plugins/datepicker/js/datepicker.js"
		type="text/javascript"></script>
	<script src="assets/plugins/inputmask/jquery.inputmask.bundle.min.js"
		type="text/javascript"></script>
	<script src="assets/plugins/autonumeric/autoNumeric.js"
		type="text/javascript"></script>

	<script src="assets/plugins/icheck/icheck.min.js"
		type="text/javascript"></script>

	<script
		src="assets/plugins/bootstrap3-wysihtml5/js/bootstrap3-wysihtml5.all.js"
		type="text/javascript"></script>
	<script
		src="assets/plugins/bootstrap3-wysihtml5/locales/bootstrap-wysihtml5.ko-KR.js"
		type="text/javascript"></script>

	<script src="assets/js/scripts.js" type="text/javascript"></script>

	<script src="assets/plugins/sparkline-chart/jquery.sparkline.min.js"
		type="text/javascript"></script>
	<script src="assets/js/chart-sparkline.js" type="text/javascript"></script>

	<iframe src="" id="_hid_edumgt_" name="_hid_edumgt_"
		style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>
</body>
</html>

<script
	src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/3.7.1/chart.js"
	integrity="sha512-Lii3WMtgA0C0qmmkdCpsG0Gjr6M0ajRyQRQSbTF6BsrVh/nhZdHpVZ76iMIPvQwz1eoXC3DmAg9K51qT5/dEVg=="
	crossorigin="anonymous" referrerpolicy="no-referrer"></script>

<script
	src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/1.1.1/Chart.js"
	integrity="sha512-nzj77jrt8uaRTkRyhHuJBtKIQu8hX6n0GRlS0OPaKe5d8csMZsRdiwjwSfCNyK9WrRh/X74Aoqw4e19xmG01eg=="
	crossorigin="anonymous" referrerpolicy="no-referrer"></script>


<script>

		jQuery(function($) {

		    'use strict';

		    var ULTRA_SETTINGS = window.ULTRA_SETTINGS || {};

		    ULTRA_SETTINGS.chartJS = function() {
		    	

		        var barChartData1 = {
		            labels: [
		            	
		            	
		            	"본인점수",
		            	"최고점",
		            	"평균점수",
		            	
		            	
		            	],
		            	
		            datasets: [{
		            	
		            	fillColor: [
		            		"rgba(33, 74, 233,1.0)",
		            		"rgba(33, 111, 77,1.0)", 
		            		"rgba(33, 55, 147,1.0)"],
		            	backgroundColor: [
		            		"rgba(33, 74, 233,1.0)",
		            		"rgba(33, 111, 77,1.0)", 
		            		"rgba(33, 55, 147,1.0)"],
		                data: [
		                	
		                	"${splist.totalpoint}",
							"${splist.mxpoint}",
							"${splist.avpoint}",
							
		                	
		                	],
		                	
		                	
		                	
		            }]

		        }
		        
		        

		        var ctxb1 = document.getElementById("bar-chartjs1").getContext("2d");
		        window.myBar = new Chart(ctxb1).Bar(barChartData1, {
		            responsive: true
		        });
		        
		        
		        
		    	
			    var marksData = {
			      labels: [
			    	  
			    	  <c:forEach var="radarList" items="${radarList}" varStatus="status">
		
						"${radarList.codename}",
		
			    	  </c:forEach>
			    	  ],
			      datasets: [{
			        label: "항목별 가중치",
			        fillColor: "rgba(55,133,99,0.9)",
			        backgroundColor: "rgba(55,133,99,0.9)",
			        data: [
			        
			        <c:forEach var="radarList" items="${radarList}" varStatus="status">
		
						${radarList.sjpoint},
		
		    	  	</c:forEach>
						
					]
			      }]
			    };
				

			    
			    var ctxb2 = document.getElementById("marksChart").getContext("2d");
		        window.myBar = new Chart(ctxb2).Radar(marksData, {
		            responsive: true
		        });
      
		        

		    };
	    

		    $(document).ready(function() {});

		    $(window).resize(function() {});

		    $(window).load(function() {
		        ULTRA_SETTINGS.chartJS();
		    });
		    

		});
		</script>





