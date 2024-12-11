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
</style>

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
					<form name="form1" action="khqsupdate" method="post"
						onsubmit="return fn_formSv()" enctype="multipart/form-data">

						<input type="hidden" id="quuid" name="quuid"
							value="${khqsvo.quuid}"> <input type="hidden" id="anscnt"
							name="anscnt" value="${khqsvo.anscnt}"> <input id="sn"
							name="sn" type="hidden" value="${khqsvo.sn}">

						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">
								<table id="customers">
									<tr>
										<td class="tdl" style="width: 9%">제목(title)</td>
										<td style="width: *" colspan="3"><input id="title"
											name="title" required type="text" class="form-control"
											value="${khqsvo.title}"></td>
										<td class="tdl" style="width: 9%">답안(수)</td>
										<td style="width: 20%">${khqsvo.anscnt}</td>
									</tr>
									<tr>
										<td class="tdl" style="width: 9%">분류</td>
										<td style="width: 20%"><select class="form-control"
											name="leccode" id="leccode" style="width: 250px" required>
												<option value="">::선택::</option>
												<c:forEach var="list" items="${leccodeList}"
													varStatus="status">
													<option value="${list.code}"
														<c:if test="${list.code eq khqsvo.leccode}">selected</c:if>>${list.codename}</option>
												</c:forEach>
										</select></td>
										<td class="tdl" style="width: 9%">타입</td>
										<td style="width: 20%"><select class="form-control"
											name="qstype" id="qstype" style="width: 250px" required											
											onchange="qstype_chg(this)">
												<option value="">::선택::</option>
												
												<option value="Q1"
												<c:if test="${khqsvo.qstype eq 'Q1'}">selected</c:if>>Q1: 단일선택</option>
												
												<option value="Q2"
												<c:if test="${khqsvo.qstype eq 'Q2'}">selected</c:if>>Q2: 단답형</option>
												
												<option value="Q3"
												<c:if test="${khqsvo.qstype eq 'Q3'}">selected</c:if>>Q3: 단답 유사답안</option>

												<option value="Q5"
													<c:if test="${khqsvo.qstype eq 'Q5'}">selected</c:if>>Q5: OX</option>
												<option value="Q6"
													<c:if test="${khqsvo.qstype eq 'Q6'}">selected</c:if>>Q6: 지문 선택</option>
												
												<option value="Q7"
													<c:if test="${khqsvo.qstype eq 'Q7'}">selected</c:if>>Q7: Drag 지문</option>
												<option value="Q8"
													<c:if test="${khqsvo.qstype eq 'Q8'}">selected</c:if>>Q8: Drag 문장</option>
													
												<option value="Q10"
													<c:if test="${khqsvo.qstype eq 'Q10'}">selected</c:if>>Q10: Click 지문</option>
												<option value="Q11"
													<c:if test="${khqsvo.qstype eq 'Q11'}">selected</c:if>>Q11: Click 문장</option>

										</select></td>
										<td class="tdl" style="width: 9%">키워드</td>
										<td style="width: *"><input type="text" id="keywrd"
											name="keywrd" value="${khqsvo.keywrd}"
											style="width: 100%; height: 30px" required></td>
									</tr>
									
									
									<tr>
										<td class="tdl" style="width: 9%">비중</td>
										<td style="width: 20%"><select class="form-control"
											name="qsbi" id="qsbi" style="width: 250px" required>
												<option value="1" <c:if test="${khqsvo.qsbi eq '1'}">selected</c:if>>1</option>
												<option value="2" <c:if test="${khqsvo.qsbi eq '2'}">selected</c:if>>2</option>
												<option value="3" <c:if test="${khqsvo.qsbi eq '3'}">selected</c:if>>3</option>
												<option value="4" <c:if test="${khqsvo.qsbi eq '4'}">selected</c:if>>4</option>
												<option value="5" <c:if test="${khqsvo.qsbi eq '5'}">selected</c:if>>5</option>
												
												<option value="6" <c:if test="${khqsvo.qsbi eq '6'}">selected</c:if>>6</option>
												<option value="7" <c:if test="${khqsvo.qsbi eq '7'}">selected</c:if>>7</option>
												<option value="8" <c:if test="${khqsvo.qsbi eq '8'}">selected</c:if>>8</option>
												<option value="9" <c:if test="${khqsvo.qsbi eq '9'}">selected</c:if>>9</option>
												<option value="10" <c:if test="${khqsvo.qsbi eq '10'}">selected</c:if>>10</option>


										</select></td>
										<td class="tdl" style="width: 9%">난이도</td>
										<td style="width: 20%"><select class="form-control"
											name="qsdi" id="qsdi" style="width: 250px" required>
												<option value="1" <c:if test="${khqsvo.qsdi eq '1'}">selected</c:if>>1</option>
												<option value="2" <c:if test="${khqsvo.qsdi eq '2'}">selected</c:if>>2</option>
												<option value="3" <c:if test="${khqsvo.qsdi eq '3'}">selected</c:if>>3</option>
												<option value="4" <c:if test="${khqsvo.qsdi eq '4'}">selected</c:if>>4</option>
												<option value="5" <c:if test="${khqsvo.qsdi eq '5'}">selected</c:if>>5</option>
												
												<option value="6" <c:if test="${khqsvo.qsdi eq '6'}">selected</c:if>>6</option>
												<option value="7" <c:if test="${khqsvo.qsdi eq '7'}">selected</c:if>>7</option>
												<option value="8" <c:if test="${khqsvo.qsdi eq '8'}">selected</c:if>>8</option>
												<option value="9" <c:if test="${khqsvo.qsdi eq '9'}">selected</c:if>>9</option>
												<option value="10" <c:if test="${khqsvo.qsdi eq '10'}">selected</c:if>>10</option>


										</select></td>
										<td class="tdl" style="width: 9%">종류(Radar)</td>
										<td style="width: *"><select class="form-control"
											name="qsri" id="qsri" style="width: 250px" required>
												<option value="문법" <c:if test="${khqsvo.qsri eq '문법'}">selected</c:if>>문법</option>
												<option value="독해" <c:if test="${khqsvo.qsri eq '독해'}">selected</c:if>>독해</option>
												<option value="어휘" <c:if test="${khqsvo.qsri eq '어휘'}">selected</c:if>>어휘</option>
												<option value="리스닝" <c:if test="${khqsvo.qsri eq '리스닝'}">selected</c:if>>리스닝</option>
												<option value="작문" <c:if test="${khqsvo.qsri eq '작문'}">selected</c:if>>작문</option>


										</select></td>
									</tr>
									
									<tr>
										<td colspan="6"><span class="span_title">기본 문장</span><br>
											<div id="editor—wrapper">
												<div id="toolbar-container"></div>
												<div id="editor-container"></div>
											</div>
											<div id="qstsubject" style="display: none">${khqsvo.qstsubject}</div>
											<input type="hidden" id="qstsubject_h" name="qstsubject_h">
										</td>
									</tr>

									<tr>
										<td colspan="6"><span class="span_title">추가 문장1</span><br>
											<textarea id="qstsubject2" name="qstsubject2"
												style="width: 99%; height: 150px">${khqsvo.qstsubject2}</textarea></td>
									</tr>

									<tr>
										<td colspan="6"><span class="span_title">추가 문장2</span><br>
											<textarea id="qstword" name="qstword"
												style="width: 99%; height: 50px">${khqsvo.qstword}</textarea></td>
									</tr>
									<tr>
										<td colspan="6"><span class="span_title">추가 문장3</span><br>
											<textarea id="qstword2" name="qstword2"
												style="width: 99%; height: 50px">${khqsvo.qstword2}</textarea></td>
									</tr>

								</table>
								<br>

								<table id="customers">
									<tr>

										<td class="tdl" style="width: 9%">답안</td>
										<td style="width: *">

											<div id="box" style="padding: 10px; margin-bottom: 5px">

												<input name='answord' 
												id="answord0"
												type="text" 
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
												style="width: 99%; height: 100px">${khqsvo.qmemo}</textarea>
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
									<button type="button" class="btn btn-warning"
										onclick="fn_formDel()">삭제</button>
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
const ans_arr = ["","","","","","",""];
function ans_input(){
	<c:forEach var="listAns" items="${listAns}" varStatus="status">
	ans_arr[${status.index}] = "${listAns.answord}";
	</c:forEach>
}
ans_input();
</script>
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
}

function fn_formSv() {
	const html = editor.getHtml();
	document.getElementById("qstsubject").innerHTML = html;
	document.getElementById("qstsubject_h").value = document.getElementById("qstsubject").innerHTML;
	//console.log(document.getElementById("qstsubject").innerHTML);
	return true;
	}
function fn_formRtn() {
document.formList.submit();}
function fn_formDel() {
if ( confirm("사용 중 변경시 데이타에 문제가 발생할 수 있습니다.") ) {
	document.form1.action="khqsdelete";document.form1.submit();}
}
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
function editor_input(){editor.dangerouslyInsertHtml(decodeUnicode(document.getElementById("qstsubject").innerHTML));}
setTimeout(function(){editor_input();},200);
</script>
<script>
function decodeUnicode(unicodeString) {var r = /\\u([\d\w]{4})/gi;unicodeString = unicodeString.replace(r, function (match, grp) {
return String.fromCharCode(parseInt(grp, 16)); } ); return unescape(unicodeString);}
function encodeUnicode(convertString) {var unicodeString = ''; for (var i=0; i < convertString.length; i++) { var theUnicode = convertString.charCodeAt(i).toString(16).toUpperCase();
while (theUnicode.length < 4) { theUnicode = '0' + theUnicode; }
theUnicode = '\\u' + theUnicode; unicodeString += theUnicode; } return unicodeString;}
</script>

<script>
        var cnt = 0;
        const box = document.getElementById("box");
        const add_textbox = () => {
            
            const newP = document.createElement('p');
            cnt++;
            newP.innerHTML = "<br>";
            newP.innerHTML += "<input name='answord' type='text' style='width:800px;height:33px;padding:10px;margin-right:25px'>";
            newP.innerHTML += "<i style='font-size:25px;color:#dd5555;pointer:cursor' class='fa fa-minus-circle' aria-hidden='true' onclick='remove(this)'></i>";

            box.appendChild(newP);
            
        }
        const remove = (obj) => {
        	
        	cnt--;
            document.getElementById('box').removeChild(obj.parentNode);
           
        }
        <c:forEach var="listAns" items="${listAns}" varStatus="status">
        add_textbox();
        console.log(cnt);
        </c:forEach>
    </script>
<script>
function answord_input() {
    var chk_obj = document.getElementsByName("answord");
    var chk_leng = chk_obj.length;
    console.log(chk_leng);
    for (i=0; i < chk_leng; i++) {
    	chk_obj[i].value = ans_arr[i];
    }
}
setTimeout(function(){answord_input();},300);
</script>
<!-- START CONTENT -->
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />