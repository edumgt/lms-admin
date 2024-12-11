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
			<div class="page-title">
				<div class="pull-left">
					<h1 class="title">Dashboard</h1>
				</div>
			</div>
		</div>
		<div class="clearfix"></div>
		<div class="col-lg-12">
			<section class="box nobox">
				<div class="content-body">

					<div class="row">
						<div class="col-md-4 col-sm-6 col-xs-6">
							<div class="r4_counter db_box">
								<i
									class='pull-left fa fa-film icon-md icon-rounded icon-primary'></i>
								<div class="stats">
									<h4>
										<strong><fmt:formatNumber value="${mvo.contcnt}"
												pattern="#,###" />명</strong>
									</h4>
									<span>수강회원 </span>
								</div>
							</div>
						</div>
						<div class="col-md-4 col-sm-6 col-xs-6">
							<div class="r4_counter db_box">
								<i
									class='pull-left fa fa-calendar icon-md icon-rounded icon-orange'></i>
								<div class="stats">
									<h4>
										<strong><fmt:formatNumber value="${mvo.timecnt}"
												pattern="#,###" />건</strong>
									</h4>
									<span>결제/신청</span>
								</div>
							</div>
						</div>
						<div class="col-md-4 col-sm-6 col-xs-6">
							<div class="r4_counter db_box">
								<i class='pull-left fa fa-eye icon-md icon-rounded icon-purple'></i>
								<div class="stats">
									<h4>
										<strong><fmt:formatNumber value="${mvo.todaycnt}"
												pattern="#,###" />개</strong>
									</h4>
									<span>개설강좌</span>
								</div>
							</div>
						</div>
						
					</div>

				</div>


			</section>
		
		
			<section class="box nobox">
					<div class="content-body">
	
						<div class="row">
							<div class="col-md-4 col-sm-6 col-xs-6">
								<div class="r4_counter db_box">
									<i
										class='pull-left fa fa-credit-card icon-md icon-rounded icon-primary'></i>
									<div class="stats">
										<h4>
											<strong><fmt:formatNumber value="${mvo.bkprice}"
													pattern="#,###" />원</strong>
										</h4>
										<span>교재매출 </span>
									</div>
								</div>
							</div>
							<div class="col-md-4 col-sm-6 col-xs-6">
								<div class="r4_counter db_box">
									
									
									<i
										class='pull-left fa fa-credit-card icon-md icon-rounded icon-orange'></i>
									<div class="stats">
										<h4>
											<strong><fmt:formatNumber value="${mvo.usercnt}"
													pattern="#,###" />원</strong>
										</h4>
										<span>강좌매출</span>
									</div>
								</div>
							</div>
							
							<div class="col-md-4 col-sm-6 col-xs-6">
								<div class="r4_counter db_box">
									<i
										class='pull-left fa fa-credit-card icon-md icon-rounded icon-warning'></i>
									<div class="stats">
										<h4>
											<strong><fmt:formatNumber value="${mvo.lecprice2}"
													pattern="#,###" />원</strong>
										</h4>
										<span>당월 총매출</span>
									</div>
								</div>
							</div>
						</div>
	
					</div>
	
	
				</section>
		</div>

		<div class="col-lg-12">

			<section class="box nobox">
				<div class="content-body">

					<div class="col-lg-12">
						<div>
							<div
								style="width:100%;text-align: center; maring-top: 50px; background-color: #fff;border-top:1px solid #eee">
								<div style="padding: 5px">최근 매출 추이</div>
								<canvas id="line-chartjs" width="1500" height="500"></canvas>
							</div>
						</div>
						<div class="clearfix"></div>

						<div style="display:none">
							<div
								style="text-align: center; maring-top: 50px; background-color: #fff;padding:15px;border-top:1px solid #eee">
								<div style="padding: 5px">500건 이상 신청 상품 분포</div>
								<canvas id="bar-chartjs" width="600" height="400"></canvas>
							</div>
						</div>
						<div class="clearfix"></div>

						<div style="display:none">
							<div
								style="text-align: center; maring-top: 50px; background-color: #fff;border-top:1px solid #eee">
								<div style="padding: 5px">주문자 전국 분포도(17개 시도 정보입력에 한정함)</div>
								<canvas id="pie-chartjs" width="500" height="500"></canvas>
							</div>
						</div>
					</div>
				</div>
			</section>


		</div>

	</section>
</section>

<div>&nbsp;</div>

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

<script src="assets/plugins/icheck/icheck.min.js" type="text/javascript"></script>

<script src="assets/plugins/chartjs-chart/Chart.min.js"
	type="text/javascript"></script>
<!-- OTHER SCRIPTS INCLUDED ON THIS PAGE - END -->


<!-- CORE TEMPLATE JS - START -->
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
			        
			        
			        var barChartData = {
				            labels: [
				            	
				            	
				            	<c:forEach var="listview22" items="${listview22}"
									varStatus="status">
				            	"${listview22.payment}", 
				            	</c:forEach>
				            	
				            	],
				            datasets: [{
				                fillColor: "rgba(81,151,179,1)",
				                strokeColor: "rgba(81,151,179,0.8)",
				                highlightFill: "rgba(81,151,179,0.8)",
				                highlightStroke: "rgba(81,151,179,1)",
				                data: [
				                	
				                	<c:forEach var="listview22" items="${listview22}"
										varStatus="status">
					            	"${listview22.cnt}", 
					            	</c:forEach>
				                	
				                	]
				            }]

				        }

				        var ctxb = document.getElementById("bar-chartjs").getContext("2d");
				        window.myBar = new Chart(ctxb).Bar(barChartData, {
				            responsive: true
				        });
	    	


	    
		
				        var pieData = [
				        	
				        	
				        	
				        	<c:forEach var="listview33" items="${listview33}" varStatus="status">
				        	
				        	{
				                value: ${listview33.cnt},
				                color: "<c:if test="${listview33.area eq '서울'}">#88eecd</c:if><c:if test="${listview33.area eq '경기'}">#33ddaa</c:if><c:if test="${listview33.area eq '인천'}">#3333dd</c:if><c:if test="${listview33.area eq '부산'}">#9696ff</c:if><c:if test="${listview33.area eq '광주'}">#338855</c:if><c:if test="${listview33.area eq '대구'}">#123269</c:if><c:if test="${listview33.area eq '울산'}">#1133bb</c:if><c:if test="${listview33.area eq '기타'}">#33bb11</c:if><c:if test="${listview33.area eq '충북'}">#800080</c:if><c:if test="${listview33.area eq '충남'}">#332233</c:if><c:if test="${listview33.area eq '전남'}">#553322</c:if><c:if test="${listview33.area eq '전북'}">#aa3366</c:if><c:if test="${listview33.area eq '경남'}">#33aa33</c:if><c:if test="${listview33.area eq '경북'}">#3311aa</c:if><c:if test="${listview33.area eq '강원'}">#cc3388</c:if>",
				                highlight: "#eeeeee",
				                label: "${listview33.area}",
				                display: true
				            }, 
				            
				            </c:forEach>

				        ];

				        var ctx11 = document.getElementById("pie-chartjs").getContext("2d");
				        window.myPie = new Chart(ctx11).Pie(pieData);
		
		
		
		
		
		};
		
		
		
		
		
		
		/*--------------------------------
		     Window Based Layout
		 --------------------------------*/
		ULTRA_SETTINGS.windowBasedLayout = function() {
			var width = window.innerWidth;
			//console.log(width);

			if ($("body").hasClass("chat-open")
					|| $("body").hasClass("sidebar-collapse")) {

				ULTRA_SETTINGS.mainmenuCollapsed();

			} else if (width < 1025) {

				// small window
				$(".page-topbar").addClass("sidebar_shift").removeClass(
						"chat_shift");
				$(".page-sidebar").addClass("collapseit").removeClass(
						"expandit");
				$("#main-content").addClass("sidebar_shift").removeClass(
						"chat_shift");
				$(".page-chatapi").removeClass("showit").addClass("hideit");
				$(".chatapi-windows").removeClass("showit").addClass("hideit");
				ULTRA_SETTINGS.mainmenuCollapsed();

			} else {

				// large window
				$(".page-topbar").removeClass("sidebar_shift chat_shift");
				$(".page-sidebar").removeClass("collapseit chat_shift");
				$("#main-content").removeClass("sidebar_shift chat_shift");
				ULTRA_SETTINGS.mainmenuScroll();
			}

		}

		/*--------------------------------
		    Viewport Checker
		 --------------------------------*/
		ULTRA_SETTINGS.viewportElement = function() {

			if ($.isFunction($.fn.viewportChecker)) {

				$('.inviewport').viewportChecker({
					callbackFunction : function(elem, action) {
						//setTimeout(function(){
						//elem.html((action == "add") ? 'Callback with 500ms timeout: added class' : 'Callback with 500ms timeout: removed class');
						//},500);
					}
				});

				$('.number_counter').viewportChecker({
					classToAdd : 'start_timer',
					offset : 10,
					callbackFunction : function(elem) {
						$('.start_timer:not(.counted)').each(count);
						//$(elem).removeClass('number_counter');
					}
				});

			}

			// start count
			function count(options) {
				var $this = $(this);
				options = $.extend({}, options || {}, $this
						.data('countToOptions')
						|| {});
				$this.countTo(options).addClass("counted");
			}
		};

		

		/*--------------------------------
		     Breadcrumb autoHidden
		 --------------------------------*/
		ULTRA_SETTINGS.breadcrumbAutoHidden = function() {

			$('.breadcrumb.auto-hidden a').on('mouseover', function() {
				$(this).removeClass("collapsed");
			});
			$('.breadcrumb.auto-hidden a').on('mouseout', function() {
				$(this).addClass("collapsed");
			});

		};

		/*--------------------------------
		     Section Box Actions
		 --------------------------------*/
		ULTRA_SETTINGS.sectionBoxActions = function() {

			$('section.box .actions .box_toggle').on(
					'click',
					function() {

						var content = $(this).parent().parent().parent().find(
								".content-body");
						if (content.hasClass("collapsed")) {
							content.removeClass("collapsed").slideDown(500);
							$(this).removeClass("fa-chevron-up").addClass(
									"fa-chevron-down");
						} else {
							content.addClass("collapsed").slideUp(500);
							$(this).removeClass("fa-chevron-down").addClass(
									"fa-chevron-up");
						}

					});

			$('section.box .actions .box_close').on('click', function() {
				content = $(this).parent().parent().parent().remove();
			});

		};

		/*--------------------------------
		     Main Menu Scroll
		 --------------------------------*/
		ULTRA_SETTINGS.mainmenuScroll = function() {

			//console.log("expand scroll menu");

			var topbar = $(".page-topbar").height();
			var projectinfo = $(".project-info").innerHeight();

			var height = window.innerHeight - topbar - projectinfo;

			$('#main-menu-wrapper').height(height).perfectScrollbar({
				suppressScrollX : true
			});
			$("#main-menu-wrapper .wraplist").height('auto');

			/*show first sub menu of open menu item only - opened after closed*/
			// > in the selector is used to select only immediate elements and not the inner nested elements.
			$("li.open > .sub-menu").attr("style", "display:block;");

		};

		/*--------------------------------
		     Collapsed Main Menu
		 --------------------------------*/
		ULTRA_SETTINGS.mainmenuCollapsed = function() {

			if ($(".page-sidebar.chat_shift #main-menu-wrapper").length > 0
					|| $(".page-sidebar.collapseit #main-menu-wrapper").length > 0) {
				//console.log("collapse menu");
				var topbar = $(".page-topbar").height();
				var windowheight = window.innerHeight;
				var minheight = windowheight - topbar;
				var fullheight = $(".page-container #main-content .wrapper")
						.height();

				var height = fullheight;

				if (fullheight < minheight) {
					height = minheight;
				}

				$('#main-menu-wrapper').perfectScrollbar('destroy');

				$(
						'.page-sidebar.chat_shift #main-menu-wrapper .wraplist, .page-sidebar.collapseit #main-menu-wrapper .wraplist')
						.height(height);

				/*hide sub menu of open menu item*/
				$("li.open .sub-menu").attr("style", "");

			}

		};

		/*--------------------------------
		     Main Menu
		 --------------------------------*/
		ULTRA_SETTINGS.mainMenu = function() {
			$('#main-menu-wrapper li a').click(
					function(e) {

						if ($(this).next().hasClass('sub-menu') === false) {
							return;
						}

						var parent = $(this).parent().parent();
						var sub = $(this).next();

						parent.children('li.open').children('.sub-menu')
								.slideUp(200);
						parent.children('li.open').children('a').children(
								'.arrow').removeClass('open');
						parent.children('li').removeClass('open');

						if (sub.is(":visible")) {
							$(this).find(".arrow").removeClass("open");
							sub.slideUp(200);
						} else {
							$(this).parent().addClass("open");
							$(this).find(".arrow").addClass("open");
							sub.slideDown(200);
						}

					});

			$("body")
					.click(
							function(e) {
								$(
										".page-sidebar.collapseit .wraplist li.open .sub-menu")
										.attr("style", "");
								$(".page-sidebar.collapseit .wraplist li.open")
										.removeClass("open");
								$(
										".page-sidebar.chat_shift .wraplist li.open .sub-menu")
										.attr("style", "");
								$(".page-sidebar.chat_shift .wraplist li.open")
										.removeClass("open");
							});

		};

		/*--------------------------------
		     Mailbox
		 --------------------------------*/
		ULTRA_SETTINGS.mailboxInbox = function() {

			$('.mail_list table .star i').click(function(e) {
				$(this).toggleClass("fa-star fa-star-o");
			});

			$('.mail_list .open-view').click(function(e) {
				window.location = 'mail-view.html';
			});

			$('.mail_view_info .labels .cc').click(function(e) {
				var ele = $(".mail_compose_cc");
				if (ele.is(":visible")) {
					ele.hide();
				} else {
					ele.show();
				}
			});

			$('.mail_view_info .labels .bcc').click(function(e) {
				var ele = $(".mail_compose_bcc");
				if (ele.is(":visible")) {
					ele.hide();
				} else {
					ele.show();
				}
			});

		};

		/*--------------------------------
		     Top Bar
		 --------------------------------*/
		ULTRA_SETTINGS.pageTopBar = function() {
			$('.page-topbar li.searchform .input-group-addon').click(
					function(e) {
						$(this).parent().parent().toggleClass("focus");
						$(this).parent().find("input").focus();
					});

			$('.page-topbar li .dropdown-menu .list').perfectScrollbar({
				suppressScrollX : true
			});

		};

		/*--------------------------------
		     Extra form settings
		 --------------------------------*/
		ULTRA_SETTINGS.extraFormSettings = function() {

			// transparent input group focus/blur
			$('.input-group .form-control').focus(
					function(e) {
						$(this).parent().find(".input-group-addon").addClass(
								"input-focus");
						$(this).parent().find(".input-group-btn").addClass(
								"input-focus");
					});

			$('.input-group .form-control').blur(
					function(e) {
						$(this).parent().find(".input-group-addon")
								.removeClass("input-focus");
						$(this).parent().find(".input-group-btn").removeClass(
								"input-focus");
					});

		};

		/*--------------------------------
		     js tree
		 --------------------------------*/
		ULTRA_SETTINGS.jsTreeINIT = function() {

			if ($.isFunction($.fn.jstree)) {
				$(function() {
					var to = false;
					$('#treedata_q').keyup(function() {
						if (to) {
							clearTimeout(to);
						}
						to = setTimeout(function() {
							var v = $('#treedata_q').val();
							$('#jstree_treedata').jstree(true).search(v);
						}, 250);
					});

					$('#jstree_treedata')
							.jstree(
									{
										"core" : {
											"animation" : 0,
											"check_callback" : true,
											"themes" : {
												"stripes" : true
											},
											'data' : {
												'url' : function(node) {
													return node.id === '#' ? 'data/ajax_demo_roots_jstree.json'
															: 'data/ajax_demo_children_jstree.json';
												},
												'data' : function(node) {
													return {
														'id' : node.id
													};
												}
											}
										},
										"types" : {
											"#" : {
												"max_children" : 1,
												"max_depth" : 4,
												"valid_children" : [ "root" ]
											},
											"root" : {
												"icon" : "assets/plugins/jstree/images/tree_icon.png",
												"valid_children" : [ "default" ]
											},
											"default" : {
												"valid_children" : [ "default",
														"file" ]
											},
											"file" : {
												"icon" : "fa fa-file",
												"valid_children" : []
											}
										},
										"checkbox" : {
											"keep_selected_style" : false
										},
										"plugins" : [ "checkbox",
												"contextmenu", "dnd", "search",
												"sort", "state", "types",
												"unique", "wholerow" ]
									});
				});

			}
		};

		/*--------------------------------
		     Vector maps
		 --------------------------------*/
		ULTRA_SETTINGS.jvectorMaps = function() {

			if ($.isFunction($.fn.vectorMap)) {

				if ($("#world-map-markers").length) {
					//@code_start
					$(function() {
						$('#world-map-markers')
								.vectorMap(
										{
											map : 'world_mill_en',
											scaleColors : [ '#1fb5ac',
													'#1fb5ac' ],
											normalizeFunction : 'polynomial',
											hoverOpacity : 0.7,
											hoverColor : false,
											regionsSelectable : true,
											markersSelectable : true,
											markersSelectableOne : true,

											onRegionOver : function(event, code) {
												//console.log('region-over', code);
											},
											onRegionOut : function(event, code) {
												//console.log('region-out', code);
											},
											onRegionClick : function(event,
													code) {
												//console.log('region-click', code);
											},
											onRegionSelected : function(event,
													code, isSelected,
													selectedRegions) {
												//console.log('region-select', code, isSelected, selectedRegions);
												if (window.localStorage) {
													window.localStorage
															.setItem(
																	'jvectormap-selected-regions',
																	JSON
																			.stringify(selectedRegions));
												}
											},

											panOnDrag : true,

											focusOn : {
												x : 0.5,
												y : 0.5,
												scale : 1,
												animate : true
											},

											regionStyle : {
												initial : {
													fill : 'white',
													'fill-opacity' : 1,
													stroke : 'none',
													'stroke-width' : 0,
													'stroke-opacity' : 1
												},
												hover : {
													fill : '#fa8564',
													'fill-opacity' : 1,
													cursor : 'pointer'
												},
												selected : {
													fill : '#fa8564'
												},
												selectedHover : {}
											},

											markerStyle : {
												initial : {
													fill : '#9972b5',
													stroke : '#9972b5',
													r : 6
												},
												hover : {
													stroke : '#FDB45C',
													"stroke-width" : 2,
													cursor : 'pointer'
												},
												selected : {
													fill : '#FDB45C',
													"stroke-width" : 0,
												},
											},
											backgroundColor : '#1fb5ac',
											markers : [
													{
														latLng : [ 41.90, 12.45 ],
														name : 'Vatican City'
													},
													{
														latLng : [ 43.73, 7.41 ],
														name : 'Monaco'
													},
													{
														latLng : [ -0.52,
																166.93 ],
														name : 'Nauru'
													},
													{
														latLng : [ -8.51,
																179.21 ],
														name : 'Tuvalu'
													},
													{
														latLng : [ 43.93, 12.46 ],
														name : 'San Marino'
													},
													{
														latLng : [ 47.14, 9.52 ],
														name : 'Liechtenstein'
													},
													{
														latLng : [ 7.11, 171.06 ],
														name : 'Marshall Islands'
													},
													{
														latLng : [ 17.3, -62.73 ],
														name : 'Saint Kitts and Nevis'
													},
													{
														latLng : [ 3.2, 73.22 ],
														name : 'Maldives'
													},
													{
														latLng : [ 35.88, 14.5 ],
														name : 'Malta'
													},
													{
														latLng : [ 12.05,
																-61.75 ],
														name : 'Grenada'
													},
													{
														latLng : [ 13.16,
																-61.23 ],
														name : 'Saint Vincent and the Grenadines'
													},
													{
														latLng : [ 13.16,
																-59.55 ],
														name : 'Barbados'
													},
													{
														latLng : [ 17.11,
																-61.85 ],
														name : 'Antigua and Barbuda'
													},
													{
														latLng : [ -4.61, 55.45 ],
														name : 'Seychelles'
													},
													{
														latLng : [ 7.35, 134.46 ],
														name : 'Palau'
													},
													{
														latLng : [ 42.5, 1.51 ],
														name : 'Andorra'
													},
													{
														latLng : [ 14.01,
																-60.98 ],
														name : 'Saint Lucia'
													},
													{
														latLng : [ 6.91, 158.18 ],
														name : 'Federated States of Micronesia'
													},
													{
														latLng : [ 1.3, 103.8 ],
														name : 'Singapore'
													},
													{
														latLng : [ 1.46, 173.03 ],
														name : 'Kiribati'
													},
													{
														latLng : [ -21.13,
																-175.2 ],
														name : 'Tonga'
													},
													{
														latLng : [ 15.3, -61.38 ],
														name : 'Dominica'
													},
													{
														latLng : [ -20.2, 57.5 ],
														name : 'Mauritius'
													},
													{
														latLng : [ 26.02, 50.55 ],
														name : 'Bahrain'
													},
													{
														latLng : [ 0.33, 6.73 ],
														name : 'São Tomé and Príncipe'
													} ]
										});
					});
					//@code_end
				}

				var mapid = "";
				mapid = $('#europe_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'europe_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 1,
							animate : true
						},
					});
				} // Europe 
				mapid = $('#in_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'in_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // India
				mapid = $('#us_aea_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'us_aea_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // USA
				mapid = $('#pt_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'pt_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Portugal
				mapid = $('#cn_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'cn_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // China
				mapid = $('#nz_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'nz_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // New Zealand
				mapid = $('#no_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'no_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Norway
				mapid = $('#es_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'es_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Spain
				mapid = $('#au_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'au_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Australia
				mapid = $('#fr_regions_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'fr_regions_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // France - Regions
				mapid = $('#th_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'th_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Thailand
				mapid = $('#co_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'co_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Colombia
				mapid = $('#be_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'be_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Belgium
				mapid = $('#ar_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'ar_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Argentina
				mapid = $('#ve_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 've_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Venezuela
				mapid = $('#it_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'it_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Italy
				mapid = $('#dk_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'dk_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Denmark
				mapid = $('#at_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'at_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Austria
				mapid = $('#ca_lcc_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'ca_lcc_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Canada
				mapid = $('#nl_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'nl_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Netherlands
				mapid = $('#se_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'se_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Sweden
				mapid = $('#pl_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'pl_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Poland
				mapid = $('#de_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'de_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Germany
				mapid = $('#fr_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'fr_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // France - Departments
				mapid = $('#za_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'za_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // South Africa
				mapid = $('#ch_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'ch_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Switzerland
				mapid = $('#us-ny-newyork_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'us-ny-newyork_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // New York City
				mapid = $('#us-il-chicago_mill_en-map');
				if (mapid.length) {
					mapid.vectorMap({
						map : 'us-il-chicago_mill_en',
						regionsSelectable : true,
						backgroundColor : '#1fb5ac',
						regionStyle : {
							initial : {
								fill : 'white',
								stroke : 'none',
							},
							hover : {
								fill : '#fa8564',
								'fill-opacity' : 1,
								cursor : 'pointer'
							},
							selected : {
								fill : '#fa8564'
							}
						},
						focusOn : {
							x : 0,
							y : 0,
							scale : 5,
							animate : true
						},
					});
				} // Chicago

			}

		};

		/*--------------------------------
		     DataTables
		 --------------------------------*/
		ULTRA_SETTINGS.dataTablesInit = function() {

			if ($.isFunction($.fn.dataTable)) {

				/*--- start ---*/

				$("#example-1").dataTable(
						{
							responsive : true,
							aLengthMenu : [ [ 10, 25, 50, 100, -1 ],
									[ 10, 25, 50, 100, "All" ] ]
						});

				/*--- end ---*/

				/*--- start ---*/

				$('#example-4').dataTable();

				/*--- end ---*/

				/* Set the defaults for DataTables initialisation */
				$
						.extend(
								true,
								$.fn.dataTable.defaults,
								{
									"sDom" : "<'row'<'col-md-6'l><'col-md-6'f>r>t<'row'<'col-md-12'p i>>",
									"sPaginationType" : "bootstrap",
									"oLanguage" : {
										"sLengthMenu" : "_MENU_"
									}
								});

				/* Default class modification */
				$.extend($.fn.dataTableExt.oStdClasses, {
					"sWrapper" : "dataTables_wrapper form-inline"
				});

				/* API method to get paging information */
				$.fn.dataTableExt.oApi.fnPagingInfo = function(oSettings) {
					return {
						"iStart" : oSettings._iDisplayStart,
						"iEnd" : oSettings.fnDisplayEnd(),
						"iLength" : oSettings._iDisplayLength,
						"iTotal" : oSettings.fnRecordsTotal(),
						"iFilteredTotal" : oSettings.fnRecordsDisplay(),
						"iPage" : oSettings._iDisplayLength === -1 ? 0 : Math
								.ceil(oSettings._iDisplayStart
										/ oSettings._iDisplayLength),
						"iTotalPages" : oSettings._iDisplayLength === -1 ? 0
								: Math.ceil(oSettings.fnRecordsDisplay()
										/ oSettings._iDisplayLength)
					};
				};

				/* Bootstrap style pagination control */
				$
						.extend(
								$.fn.dataTableExt.oPagination,
								{
									"bootstrap" : {
										"fnInit" : function(oSettings, nPaging,
												fnDraw) {
											var oLang = oSettings.oLanguage.oPaginate;
											var fnClickHandler = function(e) {
												e.preventDefault();
												if (oSettings.oApi
														._fnPageChange(
																oSettings,
																e.data.action)) {
													fnDraw(oSettings);
												}
											};

											$(nPaging)
													.addClass('')
													.append(
															'<ul class="pagination pull-right">'
																	+ '<li class="prev disabled"><a href="#"><i class="fa fa-angle-double-left"></i></a></li>'
																	+ '<li class="next disabled"><a href="#"><i class="fa fa-angle-double-right"></i></a></li>'
																	+ '</ul>');
											var els = $('a', nPaging);
											$(els[0]).bind('click.DT', {
												action : "previous"
											}, fnClickHandler);
											$(els[1]).bind('click.DT', {
												action : "next"
											}, fnClickHandler);
										},

										"fnUpdate" : function(oSettings, fnDraw) {
											var iListLength = 5;
											var oPaging = oSettings.oInstance
													.fnPagingInfo();
											var an = oSettings.aanFeatures.p;
											var i, ien, j, sClass, iStart, iEnd, iHalf = Math
													.floor(iListLength / 2);

											if (oPaging.iTotalPages < iListLength) {
												iStart = 1;
												iEnd = oPaging.iTotalPages;
											} else if (oPaging.iPage <= iHalf) {
												iStart = 1;
												iEnd = iListLength;
											} else if (oPaging.iPage >= (oPaging.iTotalPages - iHalf)) {
												iStart = oPaging.iTotalPages
														- iListLength + 1;
												iEnd = oPaging.iTotalPages;
											} else {
												iStart = oPaging.iPage - iHalf
														+ 1;
												iEnd = iStart + iListLength - 1;
											}

											for (i = 0, ien = an.length; i < ien; i++) {
												// Remove the middle elements
												$('li:gt(0)', an[i]).filter(
														':not(:last)').remove();

												// Add the new list items and their event handlers
												for (j = iStart; j <= iEnd; j++) {
													sClass = (j == oPaging.iPage + 1) ? 'class="active"'
															: '';
													$(
															'<li ' + sClass + '><a href="#">'
																	+ j
																	+ '</a></li>')
															.insertBefore(
																	$(
																			'li:last',
																			an[i])[0])
															.bind(
																	'click',
																	function(e) {
																		e
																				.preventDefault();
																		oSettings._iDisplayStart = (parseInt(
																				$(
																						'a',
																						this)
																						.text(),
																				10) - 1)
																				* oPaging.iLength;
																		fnDraw(oSettings);
																	});
												}

												// Add / remove disabled classes from the static elements
												if (oPaging.iPage === 0) {
													$('li:first', an[i])
															.addClass(
																	'disabled');
												} else {
													$('li:first', an[i])
															.removeClass(
																	'disabled');
												}

												if (oPaging.iPage === oPaging.iTotalPages - 1
														|| oPaging.iTotalPages === 0) {
													$('li:last', an[i])
															.addClass(
																	'disabled');
												} else {
													$('li:last', an[i])
															.removeClass(
																	'disabled');
												}
											}
										}
									}
								});

				/*
				 * TableTools Bootstrap compatibility
				 * Required TableTools 2.1+
				 */

				// Set the classes that TableTools uses to something suitable for Bootstrap
				$.extend(true, $.fn.DataTable.TableTools.classes, {
					"container" : "DTTT ",
					"buttons" : {
						"normal" : "btn btn-white",
						"disabled" : "disabled"
					},
					"collection" : {
						"container" : "DTTT_dropdown dropdown-menu",
						"buttons" : {
							"normal" : "",
							"disabled" : "disabled"
						}
					},
					"print" : {
						"info" : "DTTT_print_info modal"
					},
					"select" : {
						"row" : "active"
					}
				});

				// Have the collection use a bootstrap compatible dropdown
				$.extend(true, $.fn.DataTable.TableTools.DEFAULTS.oTags, {
					"collection" : {
						"container" : "ul",
						"button" : "li",
						"liner" : "a"
					}
				});

				/* Table initialisation */
				$(document)
						.ready(
								function() {
									var responsiveHelper = undefined;
									var breakpointDefinition = {
										tablet : 1024,
										phone : 480
									};
									var tableElement = $('#example');

									tableElement
											.dataTable({
												"sDom" : "<'row'<'col-md-6'l T><'col-md-6'f>r>t<'row'<'col-md-12'p i>>",
												"oTableTools" : {
													"aButtons" : [ {
														"sExtends" : "collection",
														"sButtonText" : "<i class='fa fa-cloud-download'></i>",
														"aButtons" : [ "csv",
																"xls", "pdf",
																"copy" ]
													} ]
												},
												"sPaginationType" : "bootstrap",
												"aoColumnDefs" : [ {
													'bSortable' : false,
													'aTargets' : [ 0 ]
												} ],
												"aaSorting" : [ [ 1, "asc" ] ],
												"oLanguage" : {
													"sLengthMenu" : "_MENU_ ",
													"sInfo" : "Showing _START_ to _END_ of _TOTAL_ entries"
												},
												bAutoWidth : false,
												fnPreDrawCallback : function() {
													// Initialize the responsive datatables helper once.
													if (!responsiveHelper) {
														//responsiveHelper = new ResponsiveDatatablesHelper(tableElement, breakpointDefinition);
													}
												},
												fnRowCallback : function(nRow) {
													//responsiveHelper.createExpandIcon(nRow);
												},
												fnDrawCallback : function(
														oSettings) {
													//responsiveHelper.respond();
												}
											});

									$(
											'#example_wrapper .dataTables_filter input')
											.addClass("input-medium "); // modify table search input
									$(
											'#example_wrapper .dataTables_length select')
											.addClass(
													"select2-wrapper col-md-12"); // modify table per page dropdown

									$('#example input')
											.click(
													function() {
														$(this)
																.parent()
																.parent()
																.parent()
																.toggleClass(
																		'row_selected');
													});

									/*
									 * Insert a 'details' column to the table
									 */
									var nCloneTh = document.createElement('th');
									var nCloneTd = document.createElement('td');
									nCloneTd.innerHTML = '<i class="fa fa-plus-circle"></i>';
									nCloneTd.className = "center";

									$('#example2 thead tr').each(
											function() {
												this.insertBefore(nCloneTh,
														this.childNodes[0]);
											});

									$('#example2 tbody tr').each(
											function() {
												this.insertBefore(nCloneTd
														.cloneNode(true),
														this.childNodes[0]);
											});

									/*
									 * Initialse DataTables, with no sorting on the 'details' column
									 */
									var oTable = $('#example2')
											.dataTable(
													{
														"sDom" : "<'row'<'col-md-6'l><'col-md-6'f>r>t<'row'<'col-md-12'p i>>",
														"aaSorting" : [],
														"oLanguage" : {
															"sLengthMenu" : "_MENU_ ",
															"sInfo" : "Showing _START_ to _END_ of _TOTAL_ entries"
														},
													});

									$("div.toolbar")
											.html(
													'<div class="table-tools-actions"><button class="btn btn-primary" style="margin-left:12px" id="test2">Add</button></div>');

									$(
											'#example2_wrapper .dataTables_filter input')
											.addClass("input-medium ");
									$(
											'#example2_wrapper .dataTables_length select')
											.addClass(
													"select2-wrapper col-md-12");

									/* Add event listener for opening and closing details
									 * Note that the indicator for showing which row is open is not controlled by DataTables,
									 * rather it is done here
									 */
									$('#example2 tbody td i')
											.on(
													'click',
													function() {
														var nTr = $(this)
																.parents('tr')[0];
														if (oTable
																.fnIsOpen(nTr)) {
															/* This row is already open - close it */
															this.removeClass = "fa fa-plus-circle";
															this.addClass = "fa fa-minus-circle";
															oTable.fnClose(nTr);
														} else {
															/* Open this row */
															this.removeClass = "fa fa-minus-circle";
															this.addClass = "fa fa-plus-circle";
															oTable
																	.fnOpen(
																			nTr,
																			fnFormatDetails(
																					oTable,
																					nTr),
																			'details');
														}

														/* Formating function for row details */
														function fnFormatDetails(
																oTable, nTr) {
															var aData = oTable
																	.fnGetData(nTr);
															var sOut = '<table cellpadding="5" cellspacing="0" border="0" style="padding-left:50px;" class="inner-table">';
															sOut += '<tr><td>Rendering engine:</td><td>'
																	+ aData[1]
																	+ ' '
																	+ aData[4]
																	+ '</td></tr>';
															sOut += '<tr><td>Link to source:</td><td>Could provide a link here</td></tr>';
															sOut += '<tr><td>Extra info:</td><td>And any further details here (images etc)</td></tr>';
															sOut += '</table>';

															return sOut;
														}

													});

								});

			}
		};

		/*--------------------------------
		     Pretty Photo
		 --------------------------------*/
		ULTRA_SETTINGS.loadPrettyPhoto = function() {

			if ($.isFunction($.fn.prettyPhoto)) {
				//Pretty Photo
				$("a[rel^='prettyPhoto']").prettyPhoto({
					social_tools : false
				});
			}
		};

		/*--------------------------------
		     Gallery
		 --------------------------------*/
		ULTRA_SETTINGS.isotopeGallery = function() {
			if ($.isFunction($.fn.isotope)) {

				var $portfolio_selectors = $('.portfolio-filter >li>a');
				var $portfolio = $('.portfolio-items');
				$portfolio.isotope({
					itemSelector : '.portfolio-item',
					layoutMode : 'sloppyMasonry'
				});

				$portfolio_selectors.on('click', function() {
					$portfolio_selectors.removeClass('active');
					$(this).addClass('active');
					var selector = $(this).attr('data-filter');
					$portfolio.isotope({
						filter : selector
					});
					return false;
				});

			}
		};

		/*--------------------------------
		     Tocify
		 --------------------------------*/
		ULTRA_SETTINGS.tocifyScrollMenu = function() {
			if ($.isFunction($.fn.tocify)) {
				var toc = $("#toc").tocify({
					selectors : "h2,h3,h4,h5",
					context : ".tocify-content",
					extendPage : false
				}).data("toc-tocify");
			}
		};

		

		/*--------------------------------
		     Sortable (Nestable) List
		 --------------------------------*/
		ULTRA_SETTINGS.nestableList = function() {

			$("#nestableList-1")
					.on(
							'stop.uk.nestable',
							function(ev) {
								var serialized = $(this).data('nestable')
										.serialize(), str = '';

								str = nestableIterate(serialized, 0);

								$("#nestableList-1-ev").val(str);
							});

			function nestableIterate(items, depth) {
				var str = '';

				if (!depth)
					depth = 0;

				//console.log(items);

				jQuery.each(items, function(i, obj) {
					str += '[ID: ' + obj.itemId + ']\t'
							+ nestableRepeat('—', depth + 1) + ' ' + obj.item;
					str += '\n';

					if (obj.children) {
						str += nestableIterate(obj.children, depth + 1);
					}
				});

				return str;
			}

			function nestableRepeat(s, n) {
				var a = [];
				while (a.length < n) {
					a.push(s);
				}
				return a.join('');
			}
		};

		/*--------------------------------
		     Tooltips & Popovers
		 --------------------------------*/
		ULTRA_SETTINGS.tooltipsPopovers = function() {

			$('[rel="tooltip"]')
					.each(
							function() {
								var animate = $(this).attr("data-animate");
								var colorclass = $(this).attr(
										"data-color-class");
								$(this)
										.tooltip(
												{
													template : '<div class="tooltip ' + animate + ' ' + colorclass + '"><div class="tooltip-arrow"></div><div class="tooltip-inner"></div></div>'
												});
							});

			$('[rel="popover"]')
					.each(
							function() {
								var animate = $(this).attr("data-animate");
								var colorclass = $(this).attr(
										"data-color-class");
								$(this)
										.popover(
												{
													template : '<div class="popover ' + animate + ' ' + colorclass + '"><div class="arrow"></div><h3 class="popover-title"></h3><div class="popover-content"></div></div>'
												});
							});

		};

		

		
		

		/*--------------------------------
		     Other Form component Scripts
		 --------------------------------*/
		ULTRA_SETTINGS.otherScripts = function() {

			/*--------------------------------*/

			if ($.isFunction($.fn.autosize)) {
				$(".autogrow").autosize();
			}

			/*--------------------------------*/

			// Input Mask
			if ($.isFunction($.fn.inputmask)) {
				$("[data-mask]")
						.each(
								function(i, el) {
									var $this = $(el), mask = $this
											.data('mask').toString(), opts = {
										numericInput : getValue($this,
												'numeric', false),
										radixPoint : getValue($this,
												'radixPoint', ''),
										rightAlign : getValue($this,
												'numericAlign', 'left') == 'right'
									}, placeholder = getValue($this,
											'placeholder', ''), is_regex = getValue(
											$this, 'isRegex', '');

									if (placeholder.length) {
										opts[placeholder] = placeholder;
									}

									if (mask.toLowerCase() == "phone") {
										mask = "(999) 999-9999";
									}

									if (mask.toLowerCase() == "email") {
										mask = 'Regex';
										opts.regex = "[a-zA-Z0-9._%-]+@[a-zA-Z0-9-]+\\.[a-zA-Z]{2,4}";
									}

									if (mask.toLowerCase() == "fdecimal") {
										mask = 'decimal';
										$.extend(opts, {
											autoGroup : true,
											groupSize : 3,
											radixPoint : getValue($this, 'rad',
													'.'),
											groupSeparator : getValue($this,
													'dec', ',')
										});
									}

									if (mask.toLowerCase() == "currency"
											|| mask.toLowerCase() == "rcurrency") {

										var sign = getValue($this, 'sign', '$');
										;

										mask = "999,999,999.99";
										if (mask.toLowerCase() == 'rcurrency') {
											mask += ' ' + sign;
										} else {
											mask = sign + ' ' + mask;
										}

										opts.numericInput = true;
										opts.rightAlignNumerics = false;
										opts.radixPoint = '.';

									}

									if (is_regex) {
										opts.regex = mask;
										mask = 'Regex';
									}

									$this.inputmask(mask, opts);
								});
			}

			/*---------------------------------*/

			// autoNumeric
			if ($.isFunction($.fn.autoNumeric)) {
				$('.autoNumeric').autoNumeric('init');
			}

			/*---------------------------------*/

			// Slider
			if ($.isFunction($.fn.slider)) {
				$(".slider")
						.each(
								function(i, el) {
									var $this = $(el), $label_1 = $('<span class="ui-label"></span>'), $label_2 = $label_1
											.clone(),

									orientation = getValue($this, 'vertical', 0) != 0 ? 'vertical'
											: 'horizontal',

									prefix = getValue($this, 'prefix', ''), postfix = getValue(
											$this, 'postfix', ''),

									fill = getValue($this, 'fill', ''), $fill = $(fill),

									step = getValue($this, 'step', 1), value = getValue(
											$this, 'value', 5), min = getValue(
											$this, 'min', 0), max = getValue(
											$this, 'max', 100), min_val = getValue(
											$this, 'min-val', 10), max_val = getValue(
											$this, 'max-val', 90),

									is_range = $this.is('[data-min-val]')
											|| $this.is('[data-max-val]'),

									reps = 0;

									// Range Slider Options
									if (is_range) {
										$this
												.slider({
													range : true,
													orientation : orientation,
													min : min,
													max : max,
													values : [ min_val, max_val ],
													step : step,
													slide : function(e, ui) {
														var min_val = (prefix ? prefix
																: '')
																+ ui.values[0]
																+ (postfix ? postfix
																		: ''), max_val = (prefix ? prefix
																: '')
																+ ui.values[1]
																+ (postfix ? postfix
																		: '');

														$label_1.html(min_val);
														$label_2.html(max_val);

														if (fill)
															$fill.val(min_val
																	+ ','
																	+ max_val);

														reps++;
													},
													change : function(ev, ui) {
														if (reps == 1) {
															var min_val = (prefix ? prefix
																	: '')
																	+ ui.values[0]
																	+ (postfix ? postfix
																			: ''), max_val = (prefix ? prefix
																	: '')
																	+ ui.values[1]
																	+ (postfix ? postfix
																			: '');

															$label_1
																	.html(min_val);
															$label_2
																	.html(max_val);

															if (fill)
																$fill
																		.val(min_val
																				+ ','
																				+ max_val);
														}

														reps = 0;
													}
												});

										var $handles = $this
												.find('.ui-slider-handle');

										$label_1.html((prefix ? prefix : '')
												+ min_val
												+ (postfix ? postfix : ''));
										$handles.first().append($label_1);

										$label_2.html((prefix ? prefix : '')
												+ max_val
												+ (postfix ? postfix : ''));
										$handles.last().append($label_2);
									}
									// Normal Slider
									else {

										$this
												.slider({
													range : getValue($this,
															'basic', 0) ? false
															: "min",
													orientation : orientation,
													min : min,
													max : max,
													value : value,
													step : step,
													slide : function(ev, ui) {
														var val = (prefix ? prefix
																: '')
																+ ui.value
																+ (postfix ? postfix
																		: '');

														$label_1.html(val);

														if (fill)
															$fill.val(val);

														reps++;
													},
													change : function(ev, ui) {
														if (reps == 1) {
															var val = (prefix ? prefix
																	: '')
																	+ ui.value
																	+ (postfix ? postfix
																			: '');

															$label_1.html(val);

															if (fill)
																$fill.val(val);
														}

														reps = 0;
													}
												});

										var $handles = $this
												.find('.ui-slider-handle');
										//$fill = $('<div class="ui-fill"></div>');

										$label_1.html((prefix ? prefix : '')
												+ value
												+ (postfix ? postfix : ''));
										$handles.html($label_1);

										//$handles.parent().prepend( $fill );

										//$fill.width($handles.get(0).style.left);
									}

								})
			}

			/*------------- Color Slider widget---------------*/

			function hexFromRGB(r, g, b) {
				var hex = [ r.toString(16), g.toString(16), b.toString(16) ];
				$.each(hex, function(nr, val) {
					if (val.length === 1) {
						hex[nr] = "0" + val;
					}
				});
				return hex.join("").toUpperCase();
			}

			function refreshSwatch() {
				var red = $("#slider-red").slider("value"), green = $(
						"#slider-green").slider("value"), blue = $(
						"#slider-blue").slider("value"), hex = hexFromRGB(red,
						green, blue);
				$("#slider-swatch").css("background-color", "#" + hex);
			}

			if ($.isFunction($.fn.slider)) {

				$(function() {
					$("#slider-red, #slider-green, #slider-blue").slider({
						orientation : "horizontal",
						range : "min",
						max : 255,
						value : 127,
						slide : refreshSwatch,
						change : refreshSwatch
					});
					$("#slider-red").slider("value", 235);
					$("#slider-green").slider("value", 70);
					$("#slider-blue").slider("value", 60);
				});
			}

			/*-------------------------------------*/

			/*--------------------------------*/

			// Spinner
			if ($.isFunction($.fn.spinner)) {

				$("#spinner").spinner();

				$("#spinner2").spinner({
					min : 5,
					max : 2500,
					step : 25,
					start : 1000,
					numberFormat : "C"
				});

				$("#spinner3").spinner({
					spin : function(event, ui) {
						if (ui.value > 10) {
							$(this).spinner("value", -10);
							return false;
						} else if (ui.value < -10) {
							$(this).spinner("value", 10);
							return false;
						}
					}
				});
			}
			/*------------------------------------*/

			// tagsinput
			if ($.isFunction($.fn.tagsinput)) {

				// categorize tags input
				var i = -1, colors = [ 'primary', 'info', 'warning', 'success' ];

				colors = shuffleArray(colors);

				$("#tagsinput-2").tagsinput({
					tagClass : function() {
						i++;
						return "label label-" + colors[i % colors.length];
					}
				});

				$(".mail_compose_to").tagsinput({
					tagClass : function() {
						i++;
						return "label label-" + colors[i % colors.length];
					}
				});

			}

			// Just for demo purpose
			function shuffleArray(array) {
				for (var i = array.length - 1; i > 0; i--) {
					var j = Math.floor(Math.random() * (i + 1));
					var temp = array[i];
					array[i] = array[j];
					array[j] = temp;
				}
				return array;
			}

			/*----------------------------*/

			// datepicker
			if ($.isFunction($.fn.datepicker)) {
				$(".datepicker")
						.each(
								function(i, e) {
									var $this = $(e), options = {
										minViewMode : getValue($this,
												'minViewMode', 0),
										format : getValue($this, 'format',
												'mm/dd/yyyy'),
										startDate : getValue($this,
												'startDate', ''),
										endDate : getValue($this, 'endDate', ''),
										daysOfWeekDisabled : getValue($this,
												'disabledDays', ''),
										startView : getValue($this,
												'startView', 0)
									}, $nxt = $this.next(), $prv = $this.prev();

									$this.datepicker(options);

									if ($nxt.is('.input-group-addon')
											&& $nxt.has('a')) {
										$nxt.on('click', function(ev) {
											ev.preventDefault();
											$this.datepicker('show');
										});
									}

									if ($prv.is('.input-group-addon')
											&& $prv.has('a')) {
										$prv.on('click', function(ev) {
											ev.preventDefault();

											$this.datepicker('show');
										});
									}
								});
			}

			/*-------------------------------------------*/

			// Date Range Picker
			if ($.isFunction($.fn.daterangepicker)) {
				$(".daterange")
						.each(
								function(i, e) {
									// Change the range as you desire
									var ranges = {
										'Today' : [ moment(), moment() ],
										'Yesterday' : [
												moment().subtract('days', 1),
												moment().subtract('days', 1) ],
										'Last 7 Days' : [
												moment().subtract('days', 6),
												moment() ],
										'Last 30 Days' : [
												moment().subtract('days', 29),
												moment() ],
										'This Month' : [
												moment().startOf('month'),
												moment().endOf('month') ],
										'Last Month' : [
												moment().subtract('month', 1)
														.startOf('month'),
												moment().subtract('month', 1)
														.endOf('month') ]
									};

									var $this = $(e), options = {
										format : getValue($this, 'format',
												'MM/DD/YYYY'),
										timePicker : getValue($this,
												'timePicker', false),
										timePickerIncrement : getValue($this,
												'timePickerIncrement', false),
										separator : getValue($this,
												'separator', ' - '),
									}, min_date = getValue($this, 'minDate', ''), max_date = getValue(
											$this, 'maxDate', ''), start_date = getValue(
											$this, 'startDate', ''), end_date = getValue(
											$this, 'endDate', '');

									if ($this.hasClass('add-date-ranges')) {
										options['ranges'] = ranges;
									}

									if (min_date.length) {
										options['minDate'] = min_date;
									}

									if (max_date.length) {
										options['maxDate'] = max_date;
									}

									if (start_date.length) {
										options['startDate'] = start_date;
									}

									if (end_date.length) {
										options['endDate'] = end_date;
									}

									$this
											.daterangepicker(
													options,
													function(start, end) {
														var drp = $this
																.data('daterangepicker');

														if ($this
																.hasClass('daterange-text')) {
															$this
																	.find(
																			'span')
																	.html(
																			start
																					.format(drp.format)
																					+ drp.separator
																					+ end
																							.format(drp.format));
														}
													});

									if (typeof options['ranges'] == 'object') {
										$this.data('daterangepicker').container
												.removeClass('show-calendar');
									}
								});
			}

			/*-------------------------------------*/

			// Timepicker
			if ($.isFunction($.fn.timepicker)) {
				$(".timepicker")
						.each(
								function(i, e) {
									var $this = $(e), options = {
										template : getValue($this, 'template',
												false),
										showSeconds : getValue($this,
												'showSeconds', false),
										defaultTime : getValue($this,
												'defaultTime', 'current'),
										showMeridian : getValue($this,
												'showMeridian', true),
										minuteStep : getValue($this,
												'minuteStep', 15),
										secondStep : getValue($this,
												'secondStep', 15)
									}, $nxt = $this.next(), $prv = $this.prev();

									$this.timepicker(options);

									if ($nxt.is('.input-group-addon')
											&& $nxt.has('a')) {
										$nxt.on('click', function(ev) {
											ev.preventDefault();

											$this.timepicker('showWidget');
										});
									}

									if ($prv.is('.input-group-addon')
											&& $prv.has('a')) {
										$prv.on('click', function(ev) {
											ev.preventDefault();

											$this.timepicker('showWidget');
										});
									}
								});
			}

			/*-------------------------------------*/

			// DateTimepicker
			if ($.isFunction($.fn.datetimepicker)) {

				$('.form_datetime').datetimepicker({
					//language:  'fr',
					format : "yyyy-mm-dd hh:ii",
					weekStart : 1,
					todayBtn : 1,
					autoclose : 1,
					todayHighlight : 1,
					startView : 2,
					forceParse : 0,
					showMeridian : 0
				});

				$('.form_datetime_meridian').datetimepicker({
					//language:  'fr',
					format : "dd MM yyyy - hh:ii",
					weekStart : 1,
					todayBtn : 1,
					autoclose : 1,
					todayHighlight : 1,
					startView : 2,
					forceParse : 0,
					showMeridian : 1
				});

				$('.form_datetime_lang').datetimepicker({
					language : 'fr',
					format : "yyyy-mm-dd hh:ii",
					weekStart : 1,
					todayBtn : 1,
					autoclose : 1,
					todayHighlight : 1,
					startView : 2,
					forceParse : 0,
					showMeridian : 0
				});

				/*    $('.form_date').datetimepicker({
				        weekStart: 1,
				        todayBtn:  1,
				        autoclose: 1,
				        todayHighlight: 1,
				        startView: 2,
				        minView: 2,
				        forceParse: 0
				    });
				    $('.form_time').datetimepicker({
				        //language:  'fr',
				        weekStart: 1,
				        todayBtn:  1,
				        autoclose: 1,
				        todayHighlight: 1,
				        startView: 1,
				        minView: 0,
				        maxView: 1,
				        forceParse: 0
				    });*/

			}

			/*-------------------------------------*/

			// Colorpicker
			if ($.isFunction($.fn.colorpicker)) {
				$(".colorpicker")
						.each(
								function(i, e) {
									var $this = $(e), options = {}, $nxt = $this
											.next(), $prv = $this.prev(), $view = $this
											.siblings('.input-group-addon')
											.find('.sel-color');

									$this.colorpicker(options);

									if ($nxt.is('.input-group-addon')
											&& $nxt.has('a')) {
										$nxt.on('click', function(ev) {
											ev.preventDefault();

											$this.colorpicker('show');
										});
									}

									if ($prv.is('.input-group-addon')
											&& $prv.has('a')) {
										$prv.on('click', function(ev) {
											ev.preventDefault();

											$this.colorpicker('show');
										});
									}

									if ($view.length) {
										$this.on('changeColor', function(ev) {

											$view.css('background-color',
													ev.color.toHex());
										});

										if ($this.val().length) {
											$view.css('background-color', $this
													.val());
										}
									}
								});
			}

			/*--------------------------------------*/

			// select2
			if ($.isFunction($.fn.select2)) {

				$("#s2example-1").select2({
					placeholder : 'Select your country...',
					allowClear : true
				}).on(
						'select2-open',
						function() {
							// Adding Custom Scrollbar
							$(this).data('select2').results.addClass(
									'overflow-hidden').perfectScrollbar();
						});

				$("#s2example-2").select2({
					placeholder : 'Choose your favorite US Countries',
					allowClear : true
				}).on(
						'select2-open',
						function() {
							// Adding Custom Scrollbar
							$(this).data('select2').results.addClass(
									'overflow-hidden').perfectScrollbar();
						});

				$("#s2example-4").select2(
						{
							minimumInputLength : 1,
							placeholder : 'Search',
							ajax : {
								url : "data/select2-remote-data.php",
								dataType : 'json',
								quietMillis : 100,
								data : function(term, page) {
									return {
										limit : -1,
										q : term
									};
								},
								results : function(data, page) {
									return {
										results : data
									}
								}
							},
							formatResult : function(student) {
								return "<div class='select2-user-result'>"
										+ student.name + "</div>";
							},
							formatSelection : function(student) {
								return student.name;
							}

						});
			}
			/*------------------------------------*/

			//multiselect start
			if ($.isFunction($.fn.multiSelect)) {

				$('#my_multi_select1').multiSelect();
				$('#my_multi_select2').multiSelect({
					selectableOptgroup : true
				});

				$('#my_multi_select3')
						.multiSelect(
								{
									selectableHeader : "<input type='text' class='form-control search-input' autocomplete='off' placeholder='search...'>",
									selectionHeader : "<input type='text' class='form-control search-input' autocomplete='off' placeholder='search...'>",
									afterInit : function(ms) {
										var that = this, $selectableSearch = that.$selectableUl
												.prev(), $selectionSearch = that.$selectionUl
												.prev(), selectableSearchString = '#'
												+ that.$container.attr('id')
												+ ' .ms-elem-selectable:not(.ms-selected)', selectionSearchString = '#'
												+ that.$container.attr('id')
												+ ' .ms-elem-selection.ms-selected';

										that.qs1 = $selectableSearch
												.quicksearch(
														selectableSearchString)
												.on(
														'keydown',
														function(e) {
															if (e.which === 40) {
																that.$selectableUl
																		.focus();
																return false;
															}
														});

										that.qs2 = $selectionSearch
												.quicksearch(
														selectionSearchString)
												.on(
														'keydown',
														function(e) {
															if (e.which == 40) {
																that.$selectionUl
																		.focus();
																return false;
															}
														});
									},
									afterSelect : function() {
										this.qs1.cache();
										this.qs2.cache();
									},
									afterDeselect : function() {
										this.qs1.cache();
										this.qs2.cache();
									}
								});

			}
			//multiselect end

			/*---------------------------------------*/

			if ($.isFunction($.fn.typeahead)) {

				// basic typeahead

				var substringMatcher = function(strs) {
					return function findMatches(q, cb) {
						var matches, substrRegex;

						// an array that will be populated with substring matches
						matches = [];

						// regex used to determine if a string contains the substring `q`
						substrRegex = new RegExp(q, 'i');

						// iterate through the pool of strings and for any string that
						// contains the substring `q`, add it to the `matches` array
						$.each(strs, function(i, str) {
							if (substrRegex.test(str)) {
								// the typeahead jQuery plugin expects suggestions to a
								// JavaScript object, refer to typeahead docs for more info
								matches.push({
									value : str
								});
							}
						});

						cb(matches);
					};
				};

				var states = [ 'Alabama', 'Alaska', 'Arizona', 'Arkansas',
						'California', 'Colorado', 'Connecticut', 'Delaware',
						'Florida', 'Georgia', 'Hawaii', 'Idaho', 'Illinois',
						'Indiana', 'Iowa', 'Kansas', 'Kentucky', 'Louisiana',
						'Maine', 'Maryland', 'Massachusetts', 'Michigan',
						'Minnesota', 'Mississippi', 'Missouri', 'Montana',
						'Nebraska', 'Nevada', 'New Hampshire', 'New Jersey',
						'New Mexico', 'New York', 'North Carolina',
						'North Dakota', 'Ohio', 'Oklahoma', 'Oregon',
						'Pennsylvania', 'Rhode Island', 'South Carolina',
						'South Dakota', 'Tennessee', 'Texas', 'Utah',
						'Vermont', 'Virginia', 'Washington', 'West Virginia',
						'Wisconsin', 'Wyoming' ];

				$('#typeahead-1').typeahead({
					hint : true,
					highlight : true,
					minLength : 1
				}, {
					name : 'states',
					displayKey : 'value',
					source : substringMatcher(states)
				});

				// prefetch typeahead

				var names = new Bloodhound({
					datumTokenizer : Bloodhound.tokenizers.obj
							.whitespace('name'),
					queryTokenizer : Bloodhound.tokenizers.whitespace,
					limit : 10,
					prefetch : {
						url : 'data/names.json',
						filter : function(list) {
							return $.map(list, function(name) {
								return {
									name : name
								};
							});
						}
					}
				});

				names.initialize();

				$('#typeahead-2').typeahead(null, {
					name : 'names',
					displayKey : 'name',
					source : names.ttAdapter()
				});

				// remote data

				var name_randomizer = new Bloodhound({
					datumTokenizer : Bloodhound.tokenizers.obj
							.whitespace('value'),
					queryTokenizer : Bloodhound.tokenizers.whitespace,
					// You can also prefetch suggestions
					// prefetch: 'data/typeahead-generate.php',
					remote : 'data/typeahead-generate.php?q=%QUERY'
				});

				name_randomizer.initialize();

				$('#typeahead-3').typeahead({
					hint : true,
					highlight : true
				}, {
					name : 'string-randomizer',
					displayKey : 'value',
					source : name_randomizer.ttAdapter()
				});

				// templating

				var oscar_movies = new Bloodhound({
					datumTokenizer : Bloodhound.tokenizers.obj
							.whitespace('name'),
					queryTokenizer : Bloodhound.tokenizers.whitespace,
					remote : 'data/typeahead-hp-movies.php?q=%QUERY'
				});

				oscar_movies.initialize();

				$('#typeahead-4')
						.typeahead(
								null,
								{
									name : 'oscar-movies',
									displayKey : 'value',
									source : oscar_movies.ttAdapter(),
									templates : {
										empty : [
												'<div class="empty-message">',
												'We cannot find this movie title',
												'</div>' ].join('\n'),
										suggestion : Handlebars
												.compile('<div class="clearfix" style="width:100%;display:inline-block;min-height:60px;height:auto;"><img src="data/{{cover}}" class="img-responsive pull-left" width="30" style="margin-right:10px;" /><strong>{{value}}</strong> &mdash; {{year}}<br /><span style="display:inline-block; height: 22px; overflow: hidden; white-space:nowrap; text-overflow:ellipsis; max-width: 400px;"></span></div>')
									}
								}).bind(
								'typeahead:opened',
								function() {
									$(this).data('ttTypeahead').dropdown.$menu
											.addClass('overflow-hidden')
											.perfectScrollbar();
								}).on(
								'keyup',
								function() {
									$(this).data('ttTypeahead').dropdown.$menu
											.perfectScrollbar('update');
								});

			}
			/*------------------------------------*/

			/*------------------------------------------*/

		};

		

		

		

		// Element Attribute Helper
		function getValue($el, data_var, default_val) {
			if (typeof $el.data(data_var) != 'undefined') {
				return $el.data(data_var);
			}

			return default_val;
		}

		/******************************
		 initialize respective scripts 
		 *****************************/
		$(document).ready(function() {
			ULTRA_SETTINGS.windowBasedLayout();
			ULTRA_SETTINGS.mainmenuScroll();
			ULTRA_SETTINGS.mainMenu();
			ULTRA_SETTINGS.mainmenuCollapsed();
			ULTRA_SETTINGS.pageTopBar();
			ULTRA_SETTINGS.otherScripts();
			
			
			
			ULTRA_SETTINGS.extraFormSettings();
			ULTRA_SETTINGS.tooltipsPopovers();
			ULTRA_SETTINGS.nestableList();
			
			ULTRA_SETTINGS.tocifyScrollMenu();
			ULTRA_SETTINGS.loadPrettyPhoto();
			ULTRA_SETTINGS.jvectorMaps();
			ULTRA_SETTINGS.dataTablesInit();
			ULTRA_SETTINGS.jsTreeINIT();
			ULTRA_SETTINGS.breadcrumbAutoHidden();

			ULTRA_SETTINGS.mailboxInbox();
			
			ULTRA_SETTINGS.sectionBoxActions();
			
			ULTRA_SETTINGS.viewportElement();

			
			
			
			
		});

		$(window).resize(function() {
			ULTRA_SETTINGS.windowBasedLayout();

			ULTRA_SETTINGS.isotopeGallery();

			
		});

		$(window).load(function() {
			ULTRA_SETTINGS.isotopeGallery();
			ULTRA_SETTINGS.chartJS();

		});

	});
</script>






</body>

</html>

