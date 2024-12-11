<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

		<div class='col-lg-12 col-md-12 col-sm-12 col-xs-12'>
			<div class="page-title" style="display: none">

				<div class="pull-left">
					<h1 class="title">강좌별 수강 현황</h1>
				</div>


			</div>
		</div>
		<div class="clearfix"></div>

		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">강좌별 수강 인원</h2>
					<div class="actions panel_actions pull-right">
						<ul class="list-unstyled">
							<li style="float: left;"></li>
						</ul>
					</div>
				</header>
				<div class="content-body">

					<table style="width: 100%;">
						<tr>
							<td style="width: 33%" valign="top">
								<table id="customers" style="width: 100%">


									<tr>
										<td class="tdl td_h" style="width: 80%;">강좌</td>
										<td class="td_d" style="width: 20%; text-align: center">수강인원</td>
									</tr>

									<c:forEach var="listview" items="${listview}"
										varStatus="status">

										<tr>
											<td class="tdl td_h" style="width: 50%;">${listview.payment}</td>
											<td class="td_d" style="width: 50%; text-align: right;">${listview.cnt}</td>
										</tr>

									</c:forEach>
								</table>
							</td>
							<td style="width: 5%">&nbsp;</td>
							<td style="width: 65%; height: 250px" valign="top">
								<canvas id="bar-chartjs"></canvas>
							</td>
						</tr>
					</table>

				</div>
		</div>
	</section>
	</div>

</section>
<script>
									function fn_formSubmit() {
										document.form1.submit();
									}
								</script>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

<script src="assets/plugins/chartjs-chart/Chart.min.js"
	type="text/javascript"></script>




<script>

		jQuery(function($) {

		    'use strict';

		    var ULTRA_SETTINGS = window.ULTRA_SETTINGS || {};

		    ULTRA_SETTINGS.chartJS = function() {
		    	

		        var barChartData = {
		            labels: [
		            	
		            	
		            	<c:forEach var="listview" items="${listview}"
							varStatus="status">
		            	"${listview.payment}", 
		            	</c:forEach>
		            	
		            	],
		            datasets: [{
		                fillColor: "rgba(81,151,179,1)",
		                strokeColor: "rgba(81,151,179,0.8)",
		                highlightFill: "rgba(81,151,179,0.8)",
		                highlightStroke: "rgba(81,151,179,1)",
		                data: [
		                	
		                	<c:forEach var="listview" items="${listview}"
								varStatus="status">
			            	"${listview.cnt}", 
			            	</c:forEach>
		                	
		                	]
		            }]

		        }

		        var ctxb = document.getElementById("bar-chartjs").getContext("2d");
		        window.myBar = new Chart(ctxb).Bar(barChartData, {
		            responsive: true
		        });

        


		    };






		    /******************************
		     initialize respective scripts 
		     *****************************/
		    $(document).ready(function() {});

		    $(window).resize(function() {});

		    $(window).load(function() {
		        ULTRA_SETTINGS.chartJS();
		    });

		});
		</script>


