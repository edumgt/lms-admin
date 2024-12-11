<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />
<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

		<div class='col-lg-12 col-md-12 col-sm-12 col-xs-12'>
			<div class="page-title" style="display:none">

				<div class="pull-left">
					<h1 class="title">시험 별 현황</h1>
				</div>


			</div>
		</div>
		<div class="clearfix"></div>

		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">시험 별 응시자 수</h2>
					
				</header>
				<div class="content-body">

					<table style="width: 100%">
						<tr>
							
							<td style="width: 99%" valign="top">
								<canvas id="pie-chartjs" width="700" height="640"></canvas>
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
		        var pieData = [
		        	
		        	
		        	
		        	<c:forEach var="listview" items="${listview}" varStatus="status">
		        	
		        	{
		                value: ${listview.cnt},
		                color: "#8888cd",
		                highlight: "#eeeeee",
		                label: "${listview.area}",
		                display: true
		            }, 
		            
		            </c:forEach>

		        ];

		        var ctx = document.getElementById("pie-chartjs").getContext("2d");
		        window.myPie = new Chart(ctx).Pie(pieData);

        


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


