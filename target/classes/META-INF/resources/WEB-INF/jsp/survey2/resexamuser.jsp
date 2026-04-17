<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />


<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>

		<form id="form1" name="form1" method="post"
			action="selectVwResponseOne">
			<input type="hidden" name="orderKeyword" id="orderKeyword"
				value="${searchVO.orderKeyword}" /> <input type="hidden"
				name="srch" id="srch" value="SRCH" />

			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">
							<a
								style="background-color: #333; color: #fff; padding: 3px 10px 3px 10px"
								href="javascript:history.back()">&lt; 회원정보로 이동</a>
						</h2>

					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th style="width: 20%">이름 (아이디)</th>
											<th style="width: 30%">시험명</th>
											<th style="width: 15%">응시일</th>


											<th style="width: 7%">점수</th>
											<th style="width: 7%">순위</th>
											<th style="width: 7%">최고점</th>
											<th style="width: 7%">평균</th>
											<th style="width: 7%">응시생수</th>

										</tr>
									</thead>
									<tbody>

										<tr>

											<td style="height: 40px">${splist.username}(${splist.memid})
											</td>
											<td>${splist.testname}</td>
											<td>${splist.wdate}</td>

											<td>${splist.totalpoint}</td>


											<td>${splist.ranking}</td>
											<td>${splist.mxpoint}</td>
											<td><fmt:formatNumber type="number" pattern="0.0"
													value="${ ((splist.mxpoint*10) - ((splist.mxpoint*10)%1)) * (1/10)   } " />

											</td>
											<td>${splist.tcnt}</td>

										</tr>



									</tbody>
								</table>

							</div>



						</div>



					</div>
				</section>
			</div>

		</form>



		<div class="col-lg-12">
			<section class="box ">
				<div class="content-body">
					<div class="row">
						<div class="col-md-12 col-sm-12 col-xs-12">

							<table class="table">
								<thead>
									<tr>
										<th style="width: 5%">문항순서</th>
										<th style="width: 20%">문항제목</th>
										<th style="width: 55%">지문1</th>
										<th style="width: 15%">제출답안</th>
										<th style="width: 5%">정답여부</th>


									</tr>
								</thead>
								<tbody>

									<c:forEach var="hhlist" items="${hhlist}" varStatus="status">
										<tr>
											<td>${hhlist.tord}</td>

											<td>${hhlist.title}</td>


											<td>${hhlist.qstsubject}</td>

											<td>${hhlist.edumgtsolutionanshidden}</td>
											<td><c:if test="${hhlist.jumsu eq '1'}">O</c:if> <c:if
													test="${hhlist.jumsu eq '0'}">X</c:if></td>

										</tr>
									</c:forEach>

								</tbody>
							</table>


						</div>
					</div>
				</div>
			</section>
		</div>
	</section>

</section>


<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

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
		            	
		            	fillColor: ["rgba(1, 74, 233,1.0)","rgba(147, 208, 210,0.8)", "rgba(189, 210, 147,0.8)"],
		            	backgroundColor: ["rgba(1, 74, 233,1.0)","rgba(147, 208, 210,0.8)", "rgba(189, 210, 147,0.8)"],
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
			        backgroundColor: "rgba(122,233,23,0.5)",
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





