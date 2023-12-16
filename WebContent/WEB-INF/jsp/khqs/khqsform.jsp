<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<link
	href="https://unpkg.com/@wangeditor/editor@latest/dist/css/style.css"
	rel="stylesheet">
<style>
.span_title {
	font-size: 14px;
	padding: 5px;
	background-color: #333;
	color: #fff
}

#span_title {
	font-size: 14px;
	padding: 5px;
	background-color: #333;
	color: #fff
}

#editor—wrapper {
	border: 1px solid #ccc;
	z-index: 100;
}

#toolbar-container {
	border-bottom: 1px solid #999;
}

#editor-container {
	height: 300px;
}

#toolbar-container1 {
	border-bottom: 1px solid #999;
}

#editor-container1 {
	height: 300px;
}
</style>
<!-------------- wang editor ------------------------>
<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>
		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">문항 입력</h2>
					<div class="actions panel_actions pull-right"></div>
				</header>
				<div class="content-body">
					<form name="form1" action="khqssave" method="post"
						onsubmit="return fn_formSv()" enctype="multipart/form-data">

						<input type="hidden" id="quuid" name="quuid" value="${quuid}">
						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table id="customers">
									<tr>
										<td class="tdl" style="width: 9%">제목</td>
										<td style="width: *" colspan="5"><input id="title"
											name="title" required type="text" class="form-control"
											value=""></td>
									</tr>
									<tr>
										<td class="tdl" style="width: 9%">분류</td>
										<td style="width: 20%"><select class="form-control"
											name="leccode" id="leccode" style="width: 250px" required>
												<option value="">::선택::</option>
												<c:forEach var="list" items="${leccodeList}"
													varStatus="status">
													<option value="${list.code}"
														<c:if test="${list.code}">selected</c:if>>${list.codename}</option>
												</c:forEach>
										</select></td>
										<td class="tdl" style="width: 9%">타입</td>
										<td style="width: 20%"><select class="form-control"
											name="qstype" id="qstype" style="width: 250px" required
											onchange="qstype_chg(this)">
												<option value="">::선택::</option>
												<option value="Q1">Q1: 단일선택</option>
												<option value="Q2">Q2: 단답형</option>
												
												<option value="Q3">Q3: 단답 유사답안</option>
												
												<option value="Q5">Q5: OX</option>
												<option value="Q6">Q6: 지문 선택</option>
												<option value="Q7">Q7: Drag 지문</option>
												<option value="Q8">Q8: Drag 문장</option>
												<option value="Q10">Q10: Click 지문</option>
												<option value="Q11">Q11: Click 문장</option>

										</select></td>
										<td class="tdl" style="width: 9%">키워드</td>
										<td style="width: *"><input type="text" id="keywrd"
											name="keywrd" style="width: 100%; height: 30px" required></td>
									</tr>


									<tr>
										<td class="tdl" style="width: 9%">비중</td>
										<td style="width: 20%"><select class="form-control"
											name="qsbi" id="qsbi" style="width: 250px" required>
												<option value="1">1</option>
												<option value="2">2</option>
												<option value="3">3</option>
												<option value="4">4</option>
												<option value="5">5</option>
												
												<option value="6">6</option>
												<option value="7">7</option>
												<option value="8">8</option>
												<option value="9">9</option>
												<option value="10">10</option>


										</select></td>
										<td class="tdl" style="width: 9%">난이도</td>
										<td style="width: 20%"><select class="form-control"
											name="qsdi" id="qsdi" style="width: 250px" required>
												<option value="1">1</option>
												<option value="2">2</option>
												<option value="3">3</option>
												<option value="4">4</option>
												<option value="5">5</option>
												
												<option value="6">6</option>
												<option value="7">7</option>
												<option value="8">8</option>
												<option value="9">9</option>
												<option value="10">10</option>


										</select></td>
										<td class="tdl" style="width: 9%">종류(Radar)</td>
										<td style="width: *"><select class="form-control"
											name="qsri" id="qsri" style="width: 250px" required>
												<option value="문법">문법</option>
												<option value="독해">독해</option>
												<option value="어휘">어휘</option>
												<option value="리스닝">리스닝</option>
												<option value="작문">작문</option>


										</select></td>
									</tr>

									<tr>
										<td colspan="6"><span class="span_title">기본 문장</span><br>
											<div id="editor—wrapper">
												<div id="toolbar-container"></div>
												<div id="editor-container"></div>
											</div>
											<div id="qstsubject" style="display: none"></div> <input
											type="hidden" id="qstsubject_h" name="qstsubject_h">
										</td>
									</tr>

									<tr>
										<td colspan="6"><span class="span_title">추가 문장1</span><br>

											
											
											
											
											<textarea id="qstsubject2" name="qstsubject2"
												style="width: 99%; height: 90px"></textarea></td>
									</tr>

									<tr>
										<td colspan="6"><span class="span_title">추가 문장2</span><br>
										
									
											<div id="example7"
												style="background-color:#f1f1f1;display:none;text-align: left; width: 99%; padding: 5px; color: #000">
												예시: <xmp><span class="draggable" draggable="true" id="container_1">orange</span></xmp>
											</div> 
											<div id="example8"
												style="background-color:#f1f1f1;display:none;text-align: left; width: 99%; padding: 5px; color: #000">
												예시: <xmp><span class="draggable" draggable="true" id="container_1">orange</span></xmp>
											</div> 
											
											<div id="example10"
												style="background-color:#f1f1f1;display:none;text-align: left; width: 99%; padding: 5px; color: #000">
												예시: <xmp><span class="clkspan" id="spantext1" onclick="ansadd('spantext1')">scientific</span></xmp>
											</div>
											<div id="example11"
												style="background-color:#f1f1f1;display:none;text-align: left; width: 99%; padding: 5px; color: #000">
												예시: <xmp><span class="clkspan" id="spantext1" onclick="ansadd('spantext1')">scientific</span></xmp>
											</div> 
											
									
											<textarea id="qstword" name="qstword"
												style="width: 99%; height: 200px"></textarea></td>
									</tr>
									<tr>
										<td colspan="6"><span class="span_title">추가 문장3</span><br>
											<textarea id="qstword2" name="qstword2"
												style="width: 99%; height: 90px"></textarea></td>
									</tr>

								</table>
								<br>


								<table id="customers">
									<tr>

										<td class="tdl" style="width: 9%">답안</td>
										<td style="width: *">

											<div id="box" style="padding: 10px; margin-bottom: 5px">

												<input name='answord' id="answord0" type="text"
													placeholder="답안을 입력하세요"
													style='width: 800px; height: 33px; padding: 10px; margin-right: 25px'>
												<i class="fa fa-plus-circle" aria-hidden="true"
													style="font-size: 25px; color: #5599e1; pointer: cursor"
													onclick="add_textbox()"></i>
											</div>

										</td>
									</tr>
								</table>
								<br>


								<table id="customers">
									<tr>

										<td class="tdl" style="width: 9%">해설</td>
										<td style="width: *">

											<div id="box" style="padding: 10px; margin-bottom: 5px">

												<textarea id="qmemo" name="qmemo"
													style="width: 99%; height: 100px"></textarea>
												<br>

											</div>

										</td>
									</tr>
								</table>
								<br>

								<div class="form-group">
									<button type="button" class="btn btn-gray"
										onclick="fn_formRtn()">목록</button>
									<button type="submit" class="btn btn-orange">저장</button>
								</div>


							</div>

						</div>
					</form>

				</div>
			</section>
		</div>

	</section>
</section>

<script>
function qstype_chg(_this) {
	if ( _this.value == 'Q1' ) {
		
		document.getElementById("answord0").style.borderWidth = "3px";
		document.getElementById("answord0").placeholder = "정답 번호를 입력하세요.";
	}
	
	if ( _this.value != 'Q1' ) {
		
		document.getElementById("answord0").style.borderWidth = "1px";
		document.getElementById("answord0").placeholder = "답안을 입력하세요.";
	}
	
	
	if ( _this.value == 'Q7'  ) {
		
		document.getElementById("example7").style.display = "block";
		
	}
	
	if ( _this.value != 'Q7'  ) {
		
		document.getElementById("example7").style.display = "none";
	}
	
	if ( _this.value == 'Q8'  ) {
		
		document.getElementById("example8").style.display = "block";
		
	}
	
	if ( _this.value != 'Q8'  ) {
		
		document.getElementById("example8").style.display = "none";
	}
	
    if ( _this.value == 'Q10'  ) {
		
		document.getElementById("example10").style.display = "block";
		
	}
	
	if ( _this.value != 'Q10'  ) {
		
		document.getElementById("example10").style.display = "none";
	}
	
	if (  _this.value == 'Q11' ) {
		
		document.getElementById("example11").style.display = "block";
		
	}
	
	if (  _this.value != 'Q11' ) {
		
		document.getElementById("example11").style.display = "none";
	}
}


function fn_formSv() {
	const html = editor.getHtml();
	document.getElementById("qstsubject").innerHTML = html;
	document.getElementById("qstsubject_h").value = document.getElementById("qstsubject").innerHTML;
	
	
	if ( document.getElementById("qstsubject").innerText == "") {
		alert("기본 문장 입력해 주세요");
		return false;}else{
			
			if ( document.getElementById("answord0").value == "" ) {
				alert("답안을 1개 이상 입력해 주세요");
			}else{		
			}
			
			
			
			return true;}
	}
function fn_formRtn() {document.formList.submit();}
</script>

<form name="formList" action="khqslist" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>


<jsp:include page="/WEB-INF/jsp/khqs/wangeditor.jsp" />

<script>
        
        var cnt = 0;
        const box = document.getElementById("box");
        const add_textbox = () => {
            
        	if( cnt > 4 ) {
        		
        		alert("유사 답안 갯수는 6개 까지 입니다.");
        	}else{
            const newP = document.createElement('p');
            cnt++;
            newP.innerHTML = "<br>";
            newP.innerHTML += "<input name='answord' type='text' style='width:800px;height:33px;padding:10px;margin-right:25px'>";
            newP.innerHTML += "<i style='font-size:25px;color:#dd5555;pointer:cursor' class='fa fa-minus-circle' aria-hidden='true' onclick='remove(this)'></i>";
            
            box.appendChild(newP);
        	}
           
            
            
        }
        const remove = (obj) => {
        	
        	cnt--;
            document.getElementById('box').removeChild(obj.parentNode);
           
        }
    </script>

<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
