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
						<h2 class="title pull-left">응답자별 문항답변 내역</h2>
						<div class="actions panel_actions pull-right">
							<ul class="list-unstyled">


								<li
									style="float: left; display: inline-block; vertical-align: middle; padding-top: 10px">
									<select class="form-control" name="uuid" id="uuid"
									style="width: 600px">

										<option value="0">::응답자 선택::</option>

										<c:forEach var="hhlist" items="${hhlist}" varStatus="status">

											<option
												value="${hhlist.userid}-${hhlist.testcode}">
												${hhlist.username}(${hhlist.userid}) / ${hhlist.wdate}</option>

										</c:forEach>

								</select>&nbsp;&nbsp;
								</li>

								<li style="float: left;"></li>
								<li style="float: left;">&nbsp;&nbsp;
									<button type="button" class="btn btn-primary "
										onclick="fn_formSubmit()">검색</button>

								</li>

							</ul>
						</div>
					</header>
					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<div
									style="border-bottom: 1px solid #555; height: 20px; padding: 10px; margin-bottom: 10px">&nbsp;</div>



								<table class="table" style="width:100%">
									<thead>
										<tr>
											<th style="width: 5%">이름
											<br>(아이디)</th>
											<th style="width: 18%">시험명</th>
											<th style="width: 10%">응시일</th>



											<th style="width: 5%">시험초기화</th>

											<th style="width: 22%">레포트<br>URL복사</th>

											<th style="width: 4%">점수</th>
											<th style="width: 4%">순위</th>
											<th style="width: 4%">최고점</th>
											<th style="width: 4%">평균</th>
											<th style="width: 4%">응시생수</th>

										</tr>
									</thead>
									<tbody>

										<tr>

											<td style="height:40px">${splist.username}<br>(${splist.memid})</td>
											<td>${splist.testname}</td>
											<td>${splist.wdate}</td>




											<td><button class="btn btn-danger"
													onclick="fn_clstest()">초기화</button></td>

											<td><input type="button" value="미리보기"
												class="btn btn-success" onclick="fn_popad()">
												<span
												style="color:#ee5555;padding:2px;font-size:12px;font-weight:600">&nbsp;
												아래의 URL을 복사하세요</span>
												
												<br>
												
						
						<div id="myDiv" style="border:1px solid #ddd;padding:2px;font-size:12px;font-weight:600">http://khenglish.kr/q?u=${uuid}</div>
    					<input type="button" id="myButton" value="복사">
						
						
<script>
    const myDiv = document.getElementById("myDiv");
    document.getElementById("myButton").onclick = () => {
      window.navigator.clipboard.writeText(myDiv.textContent).then(() => {
        alert("클립보드에 복사됨");
      });
    };
</script>
						
						
												
												</td>

											<td>${splist.totalpoint}</td>


											<td>${splist.ranking}</td>
											<td>${splist.mxpoint}</td>
											<td><fmt:formatNumber type="number" pattern="0.0"
													value="${ ((splist.mxpoint*10) - ((splist.mxpoint*10)%1)) * (1/10)   } " />

											</td>
											<td>${splist.tcnt}</td>

										</tr>

										<tr>

											<td style="background-color: #c9c9c9; color: #111;text-align:center;">제출답안</td>
											<td colspan="9" style="width:90%;">
											<textarea style="height:80px;width:99%;scroll-x:hidden;scroll-y:auto">${splist.answer}</textarea>
											</td>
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
							<ul style="list-style: none; margin: 0; padding: 0;">
								<li
									style="margin: 0 0 0 0; padding: 0 0 0 0; border: 0; float: left;"><canvas
										id="bar-chartjs1" width="600" height="400"></canvas></li>

								<li
									style="margin: 0 0 0 0; padding: 0 0 0 0; border: 0; float: left;">

									<canvas id="marksChart" width="600" height="400"></canvas>



								</li>




							</ul>
						</div>
					</div>
				</div>
			</section>
		</div>

		<script>
	function fn_formSubmit() {
		document.form1.action = "";
		document.form1.submit();
	}

	function fn_formGo() {
		document.form1.action = "";
		document.form1.submit();
	}
</script>

		<form name="form3" method="post">
			<input type="hidden" name="examno" value="${testcode}"> <input
				type="hidden" name="usersessionid" value="${splist.memid}">
		</form>

		<script>
	function fn_clstest() {
		
		document.form3.action = "deledmsaveexamuser";
		document.form3.target="_hid_edumgt_";
		document.form3.submit();
	}
</script>
<script>
function fn_popad() {
	window.open("http://khenglish.kr/q?u=${uuid}", "REPORTPOPUP", "toolbar=no,scrollbars=yes, width=800, height=640");

}
</script>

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





