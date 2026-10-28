<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="requestPath"
	value="${requestScope['jakarta.servlet.forward.request_uri']}" />

<div class="page-container row-fluid">
	<div class="page-sidebar ">
		<div class="page-sidebar-wrapper" id="main-menu-wrapper">
			<ul class='wraplist'>
				<li
					class="<c:if test="${fn:indexOf(requestPath, 'code') != -1}">open</c:if>
	       
	       <c:if test="${fn:indexOf(requestPath, 'statdash') != -1}">open</c:if>
	       <c:if test="${fn:indexOf(requestPath, 'vwtable') != -1}">open</c:if>
	       <c:if test="${fn:indexOf(requestPath, 'ExSaveForm') != -1}">open</c:if>
		   
		   <c:if test="${fn:indexOf(requestPath, 'excelbookupload') != -1}">open</c:if>
		   <c:if test="${fn:indexOf(requestPath, 'exceltup') != -1}">open</c:if>
	       
	       ">
					<a href="javascript:;"> <i class="fa fa-table"></i> <span
						class="title" style="font-size: 15px">기본정보관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'statdash') != -1}">active</c:if>"
							href="/#/dashboard">대시보드</a></li>



						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'code') != -1}">active</c:if>"
							href="/#/s/usercodeList">코드 관리</a></li>




						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'excelbookupload') != -1}">active</c:if>"
							href="/#/tools/excel-students">재원생 엑셀업로드</a></li>
					
					<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'exceltup') != -1}">active</c:if>"
							href="/#/tools/excel-questions">문항 엑셀업로드</a></li>



					</ul>
				</li>
				<li
					class="
            <c:if test="${fn:indexOf(requestPath, 'tutor') != -1}">open</c:if>
            <c:if test="${fn:indexOf(requestPath, 'etcgo') != -1}">open</c:if>
            <c:if test="${fn:indexOf(requestPath, 'staff') != -1}">open</c:if>
		    <c:if test="${fn:indexOf(requestPath, 'student') != -1}">open</c:if>
		    <c:if test="${fn:indexOf(requestPath, 'MemberPermi') != -1}">open</c:if>">
					<a href="javascript:;"> <i class="fa fa-users"></i> <span
						class="title" style="font-size: 15px">회원관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'student') != -1}">active</c:if>"
							href="/#/students">수강생 관리</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'etcgo') != -1}">active</c:if>"
							href="/#/s/etcgoList">보호자 관리</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'staffList') != -1}">active</c:if>"
							href="/#/s/staffList">관리자 관리</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'MemberPermi') != -1}">active</c:if>"
							href="/#/permissions">권한 관리</a></li>




					</ul>
				</li>
				<li
					class="<c:if test="${fn:indexOf(requestPath, 'course') != -1}">open</c:if>
          <c:if test="${fn:indexOf(requestPath, 'chapter') != -1}">open</c:if>
          <c:if test="${fn:indexOf(requestPath, 'Package') != -1}">open</c:if>
          <c:if test="${fn:indexOf(requestPath, 'work') != -1}">open</c:if>
          <c:if test="${fn:indexOf(requestPath, 'PackCos') != -1}">open</c:if>
          
          <c:if test="${fn:indexOf(requestPath, 'hwpdev') != -1}">open</c:if>
          ">
					<a href="javascript:;"> <i class="fa fa-university"></i> <span
						class="title" style="font-size: 15px">강좌관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'courseList') != -1}">active</c:if>
				<c:if test="${fn:indexOf(requestPath, 'courseForm') != -1}">active</c:if>
				<c:if test="${fn:indexOf(requestPath, 'courseRead') != -1}">active</c:if>"
							href="/#/courses">강좌정보관리</a></li>
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'chapter') != -1}">active</c:if>"
							href="/#/s/chapterList">강의/과제 관리</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'work') != -1}">active</c:if>"
							href="/#/s/worklist">첨삭과제 관리</a></li>
							
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'hwp') != -1}">active</c:if>"
							href="/#/tools/hwp">PDF,HWP 관리</a></li>


					</ul>
				</li>
				<li
					class="
					<c:if test="${fn:indexOf(requestPath, 'ExamUserList') != -1}">open</c:if>
					<c:if test="${fn:indexOf(requestPath, 'coupon1') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'coupon2') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'CosUser') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'RateUserList') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'Book') != -1}">open</c:if>
		
		
		"><a
					href="javascript:;"> <i class="fa fa-money"></i> <span
						class="title" style="font-size: 15px">결제관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'CosUser') != -1}">active</c:if>"
							href="/#/s/CosUserList">강좌결제내역</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'ExamUserList') != -1}">active</c:if>"
							href="/#/s/ExamUserList">시험결제내역</a></li>
							
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'BookUserList') != -1}">active</c:if>"
							href="/#/s/BookUserList">교재결제내역</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'CosExUser') != -1}">active</c:if>"
							href="/#/s/CosExUserList">취소내역</a></li>


					</ul></li>
				


				<li
					class="<c:if test="${fn:indexOf(requestPath, 'survey') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'selectVwResponse') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'qstnRead') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'qstnForm') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'khqs') != -1}">open</c:if>">
					<a href="javascript:;"> <i class="fa fa-pencil"></i> <span
						class="title" style="font-size: 15px">시험관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'khqslist') != -1}">active</c:if>
							<c:if test="${fn:indexOf(requestPath, 'khqsread') != -1}">active</c:if>
							<c:if test="${fn:indexOf(requestPath, 'khqsform') != -1}">active</c:if>"
							href="/#/s/khqslist">서술형 문항관리</a></li>

						<li><a
							class="
							<c:if test="${fn:indexOf(requestPath, 'surveyForm') != -1}">active</c:if>
							
							<c:if test="${fn:indexOf(requestPath, 'surveyList') != -1}">active</c:if>
							<c:if test="${fn:indexOf(requestPath, 'surveyRead') != -1}">active</c:if>"
							href="/#/s/surveyList">시험지 관리</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'surveypoolList') != -1}">active</c:if>
							<c:if test="${fn:indexOf(requestPath, 'qstnRead') != -1}">active</c:if>
							<c:if test="${fn:indexOf(requestPath, 'qstnForm') != -1}">active</c:if>"
							href="/#/s/surveypoolList">시험지별 문항관리</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'selectVwResponse') != -1}">active</c:if>"
							href="/#/s/selectVwResponse">응시결과 관리</a></li>



					</ul>
				</li>





				


				<li
					class="<c:if test="${fn:indexOf(requestPath, 'product') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'basket') != -1}">open</c:if>">
					<a href="javascript:;"> <i class="fa fa-book"></i> <span
						class="title" style="font-size: 15px">교재 관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'product') != -1}">active</c:if>"
							href="/#/s/productList">교재관리</a></li>
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'basket') != -1}">active</c:if>"
							href="/#/s/basketList">주문관리</a></li>

					</ul>
				</li>
				
				<li
					class="<c:if test="${fn:indexOf(requestPath, 'Post') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'StudyPList') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'bbs') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'bbcs') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'calendar') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'career') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'hpbanner') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'sms') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'Suryo') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'sample2') != -1}">open</c:if>">

					<a href="javascript:;"> <i class="fa fa-folder-open"></i> <span
						class="title" style="font-size: 15px">운영관리</span> <span
						class="arrow "></span>
				</a>

					<ul class="sub-menu">


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'calendar') != -1}">active</c:if>"
							href="/#/calendar">일정 관리</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'bbs') != -1}">active</c:if>"
							href="/#/s/bbsList">게시물 관리</a></li>


						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'StudyPList') != -1}">active</c:if>"
							href="/#/s/StudyPList">수강후기관리</a></li>




					</ul>
				</li>

				<li
					class="<c:if test="${fn:indexOf(requestPath, 'hpenvList') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'hpenv2') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'bunban') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'slbanner') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'hpenvRead') != -1}">open</c:if>
		
		<c:if test="${fn:indexOf(requestPath, 'hpenvForm') != -1}">open</c:if>">
					<a href="javascript:;"> <i class="fa fa-newspaper-o"></i> <span
						class="title" style="font-size: 15px">사업관리</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">
					
					
					<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'bunban') != -1}">active</c:if>"
							href="/#/s/bunbanList">클래스(분반)관리</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'slbanner') != -1}">active</c:if>"
							href="/#/s/slbannerList">홈피 배너관리</a></li>
							
							
							
					</ul>
				</li>
				
				<li
					class="<c:if test="${fn:indexOf(requestPath, 'MonthlyStat') != -1}">open</c:if>
		<c:if test="${fn:indexOf(requestPath, 'AreaCusStat') != -1}">open</c:if>">
					<a href="javascript:;"> <i class="fa fa-database"></i> <span
						class="title" style="font-size: 15px">통/집계</span> <span
						class="arrow "></span>
				</a>
					<ul class="sub-menu">
						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'MonthlyStat1') != -1}">active</c:if>"
							href="/#/stats/monthly">추이</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'MonthlyStat2') != -1}">active</c:if>"
							href="/#/stats/courses">강좌별 수강인원</a></li>

						<li><a
							class="<c:if test="${fn:indexOf(requestPath, 'AreaCusStat') != -1}">active</c:if>"
							href="/#/stats/exams">시험별 응시인원</a></li>

					</ul>
				</li>

			</ul>
		</div>

	</div>

</div>

<style>
	.app-footer { position: fixed; left: 0; right: 0; bottom: 0; z-index: 1000; height: 10px; line-height: 10px;
		background: #000000; color: #ffffff; font-size: 8px; font-weight: 700; letter-spacing: 2px; text-align: center; }
	.page-sidebar, #main-content { padding-bottom: 10px; }
</style>
<footer class="app-footer">EDUMGT</footer>
