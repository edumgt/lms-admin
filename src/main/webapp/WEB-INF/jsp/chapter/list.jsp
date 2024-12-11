<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<style>
.gray_mask {
	display: none;
	position: absolute;
	top: 150;
	left: 150;
	width: 100%;
	height: 100%;

	/* background:rgba(200,200,200,0.9); */
}

#popup {
	display: none;
	position: absolute;
	background: rgba(200, 200, 200, 0.9);
}
</style>

<form id="form1" name="form1" method="post" action="chapterList">
	<input type="hidden" name="coid">

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
			<div class="col-lg-12">
				<section class="box ">
					<header class="panel_header">
						<h2 class="title pull-left">강의/과제 목록</h2>


						<table style="width: 100%; border-collapse: collapse">
							<tr>
								<td class="td_d"><select id="selectlcode"
									style="width: 500px; padding-left: 10px; padding-right: 20px"
									name="code2" class="form-control m-bot15">
										<option value="">::강좌 선택::</option>
										<c:forEach var="courseList" items="${courseList}"
											varStatus="status">
											<option
												<c:if test="${courseList.leccode eq searchVO.code2}">selected</c:if>
												value=<c:out value="${courseList.leccode}"/>><c:out
													value="${courseList.lecname}" /></option>
										</c:forEach>
								</select></td>
								<td class="td_d"><button type="button"
										class="btn btn-primary " onclick="fn_formSubmit()">검색</button>
									<button type="button" class="btn btn-orange"
										onclick="fn_formGo()">신규</button></td>
							</tr>
						</table>



					</header>

					<div class="content-body">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table class="table">
									<thead>
										<tr>
											<th>#</th>

											<th>종류</th>

											<th>이름</th>

											<th>러닝타임(분)</th>
											<th>맛보기여부</th>
											<th>YoutubeURL</th>

											<th>첨부파일</th>

										</tr>
									</thead>
									<tbody>
										<c:forEach var="list" items="${chapterList}"
											varStatus="status">
											<tr>
												<td><c:out
														value="${searchVO.totRow-((searchVO.page-1)*searchVO.displayRowCount + status.index)}" /></td>


												<td><c:if test="${list.cotitle eq 'URL'}">동영상강의</c:if>
													<c:if test="${list.cotitle eq 'WORK'}">과제</c:if></td>

												<td><a href="chapterRead?sn=${list.sn}">${list.chaptitle}</a></td>

												<c:if test="${list.cotitle eq 'URL'}">
													<td>${list.runtime}</td>
													<td>${list.prv}</td>
													<td><a class="pop_open"
														href="javascript:playytb('${list.mp4url}')">PLAY</a></td>
												</c:if>

												<c:if test="${list.cotitle eq 'WORK'}">
													<td colspan="3">-</td>
												</c:if>

												<td><c:if test="${list.cotitle eq 'URL'}">-</c:if> <c:if
														test="${list.cotitle eq 'WORK'}">${list.upfile_name}</c:if>
												</td>


											</tr>
										</c:forEach>
									</tbody>
								</table>



							</div>


							<div>

								<div class="gray_mask"></div>

								<div id="popup" style="padding: 0px">
									<a class="close" style="background-color: #000; color: #fff"
										href="#">CLOSE</a>
									<div class="youtube1">
										<iframe class="youtube" width="640" height="480" id="ppp"
											frameborder="0"></iframe>
									</div>
								</div>

							</div>

							<div class="col-md-12 col-sm-12 col-xs-12"
								style='padding-top: 20px;'>
								<jsp:include page="/WEB-INF/jsp/common/pagingforSubmit.jsp" />
							</div>
						</div>
					</div>

				</section>

			</div>
		</section>
	</section>
</form>




<form name="frmData" id="frmData" method="post">
	<input type="hidden" name="mp4url" id="mp4url" value="" /> <input
		type="hidden" name="type" id="type" value="" /> <input type="hidden"
		name="leccode" id="leccode" value="" /> <input type="hidden"
		name="movcode" id="movcode" value="" />

</form>




<script>
	function fn_formSubmit() {
		document.form1.submit();
	}
</script>
<script>
	function fn_orderKey(_a) {
		document.form1.orderKeyword.value = _a;
		document.form1.submit();
	}
</script>
<script>
	function fn_formExcel() {
		document.form1.coid.value = document.getElementById("selectlcode").value;
		document.form1.action = "chapterExcel";
		if (document.form1.coid.value == "") {
			alert("강좌를 선택하세요");
			document.getElementById("selectlcode").focus();
		} else {
			document.form1.submit();
		}

	}
</script>
<script>
	function fn_formGo() {
		document.form1.coid.value = document.getElementById("selectlcode").value;
		document.form1.action = "chapterForm";
		if (document.form1.coid.value == "") {
			alert("강좌를 선택하세요");
			document.getElementById("selectlcode").focus();
		} else {
			document.form1.submit();
		}

	}
</script>
<script>
	function fn_readGo(_a, _b) {
		document.form1.coid.value = _b;
		document.form1.action = "chapterRead";

		document.form1.sn.value = _a;

		if (document.form1.coid.value == "") {
			alert("과목코드를 선택하세요");
			document.getElementById("selectlcode").focus();
		} else {
			document.form1.submit();
		}
	}
</script>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />

<script>
function playytb(_a){
	document.getElementById("ppp").src='https://www.youtube.com/embed/'+_a+'?amp;autoplay=1';
}
</script>
<script>
$(function(){
	  
    var embed = $('.youtube1');
    $('.video').empty();
    
    /* click 'PLAY'  button */
    $('.pop_open').click( function() {
      // show popup background
      $('.gray_mask').show();
      // show popup 
      $('#popup').show();
      // append youtube iframe on popup
      $('.video').append(embed);
    });
 
  /* click 'CLOSE' button */
  $('.gray_mask, .close').click( function() {
    // hide popup background
    $('#popup').hide();
    // hide popup 
    $('.gray_mask').hide();
    // empty youtube iframe on popup
    $('.video').empty(); 
  }); 
  
  /* click 'popu background' */
  $('.gray_mask, .close').click( function() {
    // hide popup background
    $('#popup').hide();
    // hide popup 
    $('.gray_mask').hide();
    // empty youtube iframe on popup
    $('.video').empty(); 
  }); 
  
});
</script>