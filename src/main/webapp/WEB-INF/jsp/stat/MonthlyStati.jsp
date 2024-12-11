<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>



<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />




<section id="main-content" class=" ">
	<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

		<div class='col-lg-12 col-md-12 col-sm-12 col-xs-12'>
			<div class="page-title" style="display:none">

				<div class="pull-left">
					<h1 class="title">월별 추이</h1>
				</div>


			</div>
		</div>
		<div class="clearfix"></div>

		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">월별 추이</h2>
					<div class="actions panel_actions pull-right">
						<ul class="list-unstyled">
							<li style="float: left;">


								<form name="form1" action="MonthlyStat1">
									조회기간&nbsp;:&nbsp; <input type="text" name="indate1"
										class="datepicker" data-format="yyyymm"
										style="width: 90px; height: 28px"
										value='<c:out value="${searchVO.indate1}"/>'>~<input
										type="text" name="indate2" class="datepicker"
										data-format="yyyymm" style="width: 90px; height: 28px"
										value='<c:out value="${searchVO.indate2}"/>'>


									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>
								</form>




							</li>




						</ul>
					</div>
				</header>
				<div class="content-body">

					<table style="width: 100%">
						<tr>
							<td style="width: 17%">
								<table id="customers" style="width: 100%">


									<tr>
										<td class="tdl td_h" style="width: 50%;">년도</td>
										<td class="td_d" style="width: 50%; text-align: center">금액</td>
									</tr>

									<c:forEach var="listviewLeft" items="${listviewLeft}"
										varStatus="status">

										<tr>
											<td class="tdl td_h" style="width: 50%;">${listviewLeft.paymonth}</td>
											<td class="td_d" style="width: 50%; text-align: right"
												><fmt:formatNumber value="${listviewLeft.pay}"
													pattern="#,###" /></td>
										</tr>

									</c:forEach>
								</table>
							</td>
							<td style="width: 10%">&nbsp;</td>
							<td style="width: *" valign="top">
								
								
								<canvas id="line-chartjs" width="1000" height="500"></canvas>
							</td>
						</tr>
					</table>

				</div>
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
		    	
		    	
		    	var lineChartData = {
		    	            labels: [
		    	            	
		    	            	
		    	            	<c:forEach var="listview" items="${listview}"
									varStatus="status">
				            	"${listview.paymonth}", 
				            	</c:forEach>
		    	            	
		    	            	],
		    	            datasets: [{
		    	                label: "매출추이",
		    	                fillColor: "rgba(199,199,199,0.2)",
		    	                strokeColor: "rgba(31,181,172,1)",
		    	                pointColor: "rgba(31,181,172,1)",
		    	                pointStrokeColor: "#fff",
		    	                pointHighlightFill: "#fff",
		    	                pointHighlightStroke: "rgba(31,181,172,1)",
		    	                data: [
		    	                
		    	            	<c:forEach var="listview" items="${listview}"
								varStatus="status">
			            	"${listview.pay}", 
			            	</c:forEach>
		    	            	]
		    	            }]

		    	        }


		    	        
		    	        var ctxb = document.getElementById("line-chartjs").getContext("2d");
				        window.myLine = new Chart(ctxb).Line(lineChartData, {
				            
				        });
		    	


		    };


		    $(document).ready(function() {});

		    $(window).resize(function() {});

		    $(window).load(function() {
		        ULTRA_SETTINGS.chartJS();
		    });

		});
		</script>


