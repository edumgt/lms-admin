<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<jsp:include page="/WEB-INF/jsp/common/userinfo.jsp" />
<jsp:include page="/WEB-INF/jsp/common/menu.jsp" />

<link href="assets/css/jsonTree.css" rel="stylesheet" type="text/css" />

<form name="form1" action="qstnSaveHjj" method="post"
	enctype="multipart/form-data">

	<section id="main-content" class=" ">
		<section class="wrapper"
			style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>


			<div class="col-lg-12">
				<section class="box">
					<header class="panel_header">
						<h2 class="title pull-left">시험 문항 상세</h2>
						<div class="actions panel_actions pull-right"></div>
					</header>
					<div class="content-body">

						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table id="customers">


									<tr>


										<td class="tdl" style="width: 15%">시험코드-서브번호</td>
										<td style="width: 35%">${testcode}_${subidx}<input
											type="hidden" name="testcode" value="${testcode}"> <input
											type="hidden" name="subidx" value="${subidx}"> <input
											type="hidden" name="idx" value="${surveypool.idx}">

										</td>

										<td class="tdl" style="width: 15%">문항속성(방사형차트용)</td>
										<td style="width: 35%"><select class="form-control"
											name="qtype" id="qtype" style="width: 250px">
												<option value="">::선택::</option>
												<c:forEach var="code2List" items="${code2List}"
													varStatus="status">
													<option value="${code2List.code}"
														<c:if test="${code2List.code eq surveypool.qtype}">selected</c:if>>${code2List.codename}</option>
												</c:forEach>
										</select></td>

									</tr>


									<tr>


										<td class="tdl" style="width: 15%">순서</td>
										<td style="width: 35%"><input type="text" name="qnum"
											value="${surveypool.qnum}"></td>

										<td class="tdl" style="width: 15%">정답번호</td>
										<td style="width: 35%"><input type="text" name="answer"
											value="${surveypool.answer}"></td>

									</tr>

									<tr>
										<td colspan="4" style="color: #ee0000">문항/해설 이미지는 동시에
											수정하셔야 합니다</td>
									</tr>

									<tr>

										<td class="tdl" style="width: 15%">문항 이미지</td>
										<td style="width: 35%"><input type="file"
											name="titlefile"> <c:if
												test="${ not empty surveypool.title  }">
												<img src="/admin/data/testimg/${surveypool.title}"
													style="border: 1px solid #ddd; width: 90%">
											</c:if> <input type="button" class="btn btn-success"
											onclick="apicall()" value="Text추출"></td>



										<td class="tdl" style="width: 15%">해설 이미지</td>
										<td style="width: 35%"><input type="file" name="imgfile">
											<c:if test="${ not empty surveypool.upfile_name  }">
												<img src="/admin/data/testimg/${surveypool.upfile_name}"
													style="border: 1px solid #ddd; width: 90%">
											</c:if> <input type="button" class="btn btn-success"
											onclick="apicall()" value="Text추출"></td>

									</tr>

									<tr>

										<td class="tdl" style="width: 15%">음성해설</td>
										<td style="width: 85%; padding: 5px" colspan="3">
											<div id="ans"
												style="overflow: hidden; width: 1px; height: 1px; border: 1px solid #fff"></div>
											<textarea id="textans"
												style="width: 100%; height: 200px; border: 1px solid #ddd"></textarea>

											<input type="button" class="btn btn-danger"
											onclick="apicall2()" value="TTS음성변환"> <br>

											<p style="width: 100%; text-align: right; margin-top: -30px">
												<audio id="voiceurl"></audio>
											</p>

										</td>

									</tr>


									<tr>

										<td class="tdl" style="width: 15%">메타정보</td>
										<td style="width: 35%">

											<div id="box" style="padding: 10px; margin-bottom: 5px">
												<input name='keys' id='keys' type="text" placeholder="key"
													style='width: 150px; height: 33px; padding: 10px; margin-right: 10px'>
												<input name='vals' id='vals' type="text" placeholder="value"
													style='width: 250px; height: 33px; padding: 10px; margin-right: 20px'>
												<i class="fa fa-plus-circle" aria-hidden="true"
													style="font-size: 25px; color: #5599e1; pointer: cursor"
													onclick="add_textbox()"></i>
											</div>

										</td>

										<td style="width: *" colspan="2"><c:if
												test="${ not empty surveypool.content  }">

												<div id="wrapper"></div>
											</c:if></td>

									</tr>
								</table>

							</div>
						</div>

						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray" onclick="fn_formRtn()">목록</button>


							<button type="button" class="btn btn-purple"
								onclick="fn_formDel()">삭제</button>

							<button type="submit" class="btn btn-orange">저장</button>
						</div>

					</div>
				</section>

			</div>

		</section>

	</section>


</form>



<script>
        const add_textbox = () => {
            const box = document.getElementById("box");
            const newP = document.createElement('p');
            newP.innerHTML = "<br><input name='keys' id='keys' type='text' placeholder='key' style='width:150px;height:33px;padding:10px;margin-right:15px'>";
            newP.innerHTML += "<input name='vals' id='vals' type='text' placeholder='value' style='width:250px;height:33px;padding:10px;margin-right:25px'>";
            newP.innerHTML += "<i style='font-size:25px;color:#dd5555;pointer:cursor' class='fa fa-minus-circle' aria-hidden='true' onclick='remove(this)'></i>";
            
            box.appendChild(newP);
        }
        const remove = (obj) => {
            document.getElementById('box').removeChild(obj.parentNode);
        }
    </script>

<script>
function fn_formRtn(){
	location.href="surveypoolList";
}

function fn_formDel(){
	if ( confirm('문항 삭제로 응시자 성적 및 전체 시험지 구성에 오류가 발생합니다.\n삭제하겠습니까?')) {
	document.form1.action = "qstnDel";
	document.form1.submit();
	}else{
		
	}
}
</script>

<form name="formList" action="surveypoolList" method="post">
	<input type="hidden" name="svyno" value="${testcode}_${subidx}">
</form>

<script src="assets/js/jsonTree.js"></script>
<script>
function vwjson(){
	var wrapper = document.getElementById("wrapper");
	var data;
	var dataStr = '{"Question": {"Qimg": "file","Aimg": "file","Rans": "${surveypool.answer}","Ordno": "${surveypool.qnum}","Etc": {"Items": [${surveypool.content}]}}}';
	try {
	    data = JSON.parse(dataStr);
	} catch (e) {}
	var tree = jsonTree.create(data, wrapper);
	tree.expand(function(node) {
	   return node.childNodes.length < 2 || node.label === 'Question';
	});
}
<c:if test="${ not empty surveypool.content  }">vwjson();</c:if>
</script>

<script>
async function apicall(){
	
	const data = null;

	const xhr = new XMLHttpRequest();
	xhr.withCredentials = true;

	xhr.addEventListener('readystatechange', function () {
		if (this.readyState === this.DONE) {
			
			
			let txt = JSON.parse(this.responseText,function(key,value) { 
				
					if ( key == "ccMemAddress2") { 
						
				        
							document.getElementById("ans").innerHTML = decodeUnicode(value);
							document.getElementById("textans").value = document.getElementById("ans").innerHTML;
							document.getElementById("textans").value = document.getElementById("textans").value.replace(/\r\n/ig, " ");
							document.getElementById("textans").value = document.getElementById("textans").value.replace(/\\n/ig, " ");
							document.getElementById("textans").value = document.getElementById("textans").value.replace(/\n/ig, " ");
							
							alert("텍스트 추출 작업을 완료 하였습니다.\n음성파일 기준 글자수를 30글자 내외로 조정하시기 바랍니다.");
							
							
						
					}
				
				}
			);
			
			
		}
	});

	xhr.open('GET', 'https://ocr-extract-text.p.rapidapi.com/ocr?url=https%3A%2F%2Fwww.edumgt.co.kr%2Fhps%2F3.jpg');
	xhr.setRequestHeader('content-type', 'application/octet-stream');
	xhr.setRequestHeader('X-RapidAPI-Key', 'f4935b25f4msh7817f5dc76a9778p1692abjsn53d0a21449bc');
	xhr.setRequestHeader('X-RapidAPI-Host', 'ocr-extract-text.p.rapidapi.com');

	xhr.send(data);

	
}
</script>

<script>
async function apicall2(){
	
	const data = 'voice_code=ko-KR-1&text=' + document.getElementById("textans").value + '&speed=1.00&pitch=1.00&output_type=audio_url';

	const xhr = new XMLHttpRequest();
	xhr.withCredentials = true;

	xhr.addEventListener('readystatechange', function () {
			if (this.readyState === this.DONE) {
				
				
		
			
				let url = JSON.parse(this.responseText,function(key,value) { 
					
						if ( key == "audio_url") {
								
								
								document.getElementById("voiceurl").src = value;
								alert("음성파일 작업을 완료 하였습니다.");
										
						}
						
				}
			);
			
			
		}
	});

	xhr.open('POST', 'https://cloudlabs-text-to-speech.p.rapidapi.com/synthesize');
	xhr.setRequestHeader('content-type', 'application/x-www-form-urlencoded');
	xhr.setRequestHeader('X-RapidAPI-Key', 'f4935b25f4msh7817f5dc76a9778p1692abjsn53d0a21449bc');
	xhr.setRequestHeader('X-RapidAPI-Host', 'cloudlabs-text-to-speech.p.rapidapi.com');

	xhr.send(data);

}

</script>

<script>
function decodeUnicode(unicodeString) {
	var r = /\\u([\d\w]{4})/gi;
	unicodeString = unicodeString.replace(r, function (match, grp) {
	    return String.fromCharCode(parseInt(grp, 16)); } );
	return unescape(unicodeString);
}


function encodeUnicode(convertString) {
	var unicodeString = '';
	for (var i=0; i < convertString.length; i++) {
		var theUnicode = convertString.charCodeAt(i).toString(16).toUpperCase();

		while (theUnicode.length < 4) {
			theUnicode = '0' + theUnicode;
		}

		theUnicode = '\\u' + theUnicode;
		unicodeString += theUnicode;
	}

	return unicodeString;
}
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


