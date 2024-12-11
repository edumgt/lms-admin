<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<section id="main-content">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
			<section class="box ">
				<div class="content-body">
					<div class="row">
						<div id='calendar' class="col-md-12 col-sm-9 col-xs-9"></div>

					</div>
				</div>
			</section>
		</div>
	</section>
</section>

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

<script src="assets/plugins/icheck/icheck.min.js" type="text/javascript"></script>

<script src="assets/plugins/calendar/moment.min.js"
	type="text/javascript"></script>
<script src="assets/plugins/calendar/fullcalendar.min.js"
	type="text/javascript"></script>
<script>
jQuery(function($) {
    'use strict';
    var ULTRA_SETTINGS = window.ULTRA_SETTINGS || {};
    ULTRA_SETTINGS.mainmenuScroll = function() {
        var topbar = $(".page-topbar").height();
        var projectinfo = $(".project-info").innerHeight();
        var height = window.innerHeight - topbar - projectinfo;
        $('#main-menu-wrapper').height(height).perfectScrollbar({
            suppressScrollX: true
        });
        $("#main-menu-wrapper .wraplist").height('auto');
        $("li.open > .sub-menu").attr("style", "display:block;");
    };

    ULTRA_SETTINGS.mainmenuCollapsed = function() {

        if ($(".page-sidebar.chat_shift #main-menu-wrapper").length > 0 || $(".page-sidebar.collapseit #main-menu-wrapper").length > 0) {
            //console.log("collapse menu");
            var topbar = $(".page-topbar").height();
            var windowheight = window.innerHeight;
            var minheight = windowheight - topbar;
            var fullheight = $(".page-container #main-content .wrapper").height();

            var height = fullheight;

            if (fullheight < minheight) {
                height = minheight;
            }

            $('#main-menu-wrapper').perfectScrollbar('destroy');

            $('.page-sidebar.chat_shift #main-menu-wrapper .wraplist, .page-sidebar.collapseit #main-menu-wrapper .wraplist').height(height);

            /*hide sub menu of open menu item*/
            $("li.open .sub-menu").attr("style", "");

        }

    };




    /*--------------------------------
         Main Menu
     --------------------------------*/
    ULTRA_SETTINGS.mainMenu = function() {
        $('#main-menu-wrapper li a').click(function(e) {

            if ($(this).next().hasClass('sub-menu') === false) {
                return;
            }

            var parent = $(this).parent().parent();
            var sub = $(this).next();

            parent.children('li.open').children('.sub-menu').slideUp(200);
            parent.children('li.open').children('a').children('.arrow').removeClass('open');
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

        $("body").click(function(e) {
            $(".page-sidebar.collapseit .wraplist li.open .sub-menu").attr("style","");
            $(".page-sidebar.collapseit .wraplist li.open").removeClass("open");
            $(".page-sidebar.chat_shift .wraplist li.open .sub-menu").attr("style","");
            $(".page-sidebar.chat_shift .wraplist li.open").removeClass("open");
        });

    };



    
    ULTRA_SETTINGS.pageTopBar = function() {
        $('.page-topbar li.searchform .input-group-addon').click(function(e) {
            $(this).parent().parent().toggleClass("focus");
            $(this).parent().find("input").focus();
        });

        $('.page-topbar li .dropdown-menu .list').perfectScrollbar({
            suppressScrollX: true
        });

    };


    ULTRA_SETTINGS.uiCalendar = function() {
        if ($.isFunction($.fn.fullCalendar)) {
            var date = new Date();
            var d = date.getDate();
            var m = date.getMonth();
            var y = date.getFullYear();
            $('#calendar').fullCalendar({
				header: {
                    
                },
				views: {
					month: { 
					  titleFormat: 'YYYY.MM.DD'
					  
					}
				  },
				  
                editable: false,
                eventLimit: true, 
                droppable: false,
				
                events: [ 
                	
                <c:forEach var="listview" items="${listview}" varStatus="status">
					
                {
                    id: <c:out value="${listview.sn}" />,
                    
					
                    <c:if test="${!empty listview.title}">
                    title: " : ${listview.title}",
                    </c:if>
                    <c:if test="${empty listview.title}">
                    title: " : ${listview.cuhp}",
                    </c:if>
					
					
                    <c:if test="${'0' eq listview.ddd}">
                    start: new Date(y, m, d, <c:out value="${listview.hh}" />, <c:out value="${listview.mi}" />),
                    </c:if>
					
                    <c:if test="${'0' ne listview.ddd}">
                    start: new Date(y, m, d <c:out value="${listview.ddd}" />, <c:out value="${listview.hh}" />, <c:out value="${listview.mi}" />),
                    </c:if>
                    
                    
                    allDay: false,
					
                    <c:if test="${listview.prgcode < 999}">
                    color: '#cc7468',
					</c:if>
                    
                    <c:if test="${999 < listview.prgcode}">
                    color: '#2A8156',
					</c:if>
                    
                    url: "javascript:winpopup('${listview.sn}')"
				
                }, 
                
                </c:forEach>
				
				
				],
            
			
			
				dayClick: function (date, jsEvent, view) {
                    
					winpopup2(date.format());

					
                }
			
			});



        }

    };

    function getValue($el, data_var, default_val) {
        if (typeof $el.data(data_var) != 'undefined') {
            return $el.data(data_var);
        }

        return default_val;
    }

    $(document).ready(function() {
        
        ULTRA_SETTINGS.mainmenuScroll();
        ULTRA_SETTINGS.mainMenu();
        ULTRA_SETTINGS.mainmenuCollapsed();
        ULTRA_SETTINGS.pageTopBar();
        
        ULTRA_SETTINGS.uiCalendar();
        
    });

    $(window).resize(function() {
        
    });

    $(window).load(function() {
        
    });

});


</script>

<script>
function winpopup(_a){
window.open("vwcal?sn="+_a, "VWCAL", "toolbar=no,scrollbars=no,width=30,height=30,resizable=no,status=no,modal=yes,titlebar=no");
}	
</script>

<script>
function winpopup2(_a){
window.open("newcal?ymd="+_a, "NEWCAL", "toolbar=no,scrollbars=no,width=30,height=30,resizable=no,status=no,modal=yes,titlebar=no");
}	
</script>

<script src="assets/plugins/sparkline-chart/jquery.sparkline.min.js"
	type="text/javascript"></script>
<script src="assets/js/chart-sparkline.js" type="text/javascript"></script>

<jsp:include page="/WEB-INF/jsp/common/footerModalScript.jsp" />

<iframe src="" id="_hid_edumgt_" name="_hid_edumgt_"
	style="border: 1px solid #eee; width: 1px; height: 1px"></iframe>


<script>
	function popupuser(_url) {
		window.open(_url,"POPUSER", "toolbar=no,scrollbars=yes, width=1100, height=800");
	}
</script>

<script>
	function popupuser2(_url) {
		window.open(_url,"POPUSERSURYO", "toolbar=no,scrollbars=yes, width=840, height=1100");
	}
</script>



</body>

</html>












