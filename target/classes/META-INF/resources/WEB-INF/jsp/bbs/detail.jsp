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
#editor—wrapper {
	border: 1px solid #ccc;
	z-index: 100; /* If you need */
}

#toolbar-container {
	border-bottom: 1px solid #999;
}

#editor-container {
	height: 400px;
}
</style>

<section id="main-content" class=" ">
	<section class="wrapper"
		style='margin-top: 60px; display: inline-block; width: 100%; padding: 15px 0 0 15px;'>



		<div class="col-lg-12">
			<section class="box ">
				<header class="panel_header">
					<h2 class="title pull-left">게시물 상세</h2>
				</header>

				<div class="content-body">

					<form name="form1" action="bbsSave" method="post"
						enctype="multipart/form-data">

						<input name="sn" type="hidden" class="form-control"
							value="${bbs.idx}"> <input name="idx" type="hidden"
							class="form-control" value="${bbs.idx}">


						<div class="row">
							<div class="col-md-12 col-sm-12 col-xs-12">


								<table id="customers">


									<tr>


										<td class="tdl" style="width: 15%">분류</td>
										<td style="width: *" colspan="3">${bbs.catname}(${bbs.code})</td>

									</tr>

									<tr>


										<td class="tdl" style="width: 15%">제목</td>
										<td style="width: *" colspan="3"><input name="subject"
											type="text" class="form-control" value="${bbs.subject}"></td>

									</tr>


									<tr>


										<td class="tdl" style="width: 15%">작성자아이디</td>
										<td style="width: 35%">${bbs.memid}</td>



										<td class="tdl" style="width: 15%">작성일자</td>
										<td style="width: 35%">${bbs.wdate}</td>



									</tr>



									<tr>


										<td class="tdl" style="width: 15%">내용</td>
										<td style="width: *" colspan="3">




											<div id="editor—wrapper">
												<div id="toolbar-container"></div>
												<div id="editor-container"></div>
											</div>



											<textarea name="content" 
												style="height: 1px; display: none"></textarea>
											<div id="content"
												style="height: 1px; display: none">${bbs.content}</div> 
												
											<c:if
												test='${bbs.code eq "ONE"}'>
												<hr>
												<br>관리자답변(40자제한)<br>

												<textarea name="category" class="form-control"
													style="height: 100px" rows="2">${bbs.category}</textarea>
											</c:if>
										</td>

									</tr>


								</table>

								<div class="form-group" style="display: block">

									<div class="controls">
										<label class="form-label" for="img1file">첨부파일</label> <input
											type="file" name="img1file" id="img1file" />
										<c:if test="${ !empty bbs.upfile5 }">
											<a href="/admin/${bbs.upfile5}">${bbs.upfile5 }</a>
										</c:if>
									</div>
								</div>

							</div>

						</div>







						<div class="form-group" style="margin-top: 20px">

							<button type="button" class="btn btn-gray" onclick="fn_formRtn()">목록</button>

							<button type="button" class="btn btn-purple"
								onclick="fn_formDel()">삭제</button>

							<button type="button" class="btn btn-orange"
								onclick="fn_formSv()">저장</button>
						</div>




					</form>


				</div>
			</section>
		</div>

	</section>
</section>

<script>
						function fn_formSv() {
							
							const html = editor.getHtml();
							document.form1.content.value = html;
							
							document.form1.submit();
						}
						function fn_formRtn() {
							document.formList.submit();

						}
						function fn_formDel() {
							document.form1.action = "bbsDelete2";
							document.form1.submit();

						}
					</script>
<form name="formList" action="bbsList" method="post">
	<input type="hidden" name="searchType"
		value="<c:out value="${searchVO.searchType}"/>"> <input
		type="hidden" name="searchKeyword"
		value="<c:out value="${searchVO.searchKeyword}"/>"> <input
		type="hidden" name="orderKeyword"
		value="<c:out value="${fn:trim(searchVO.orderKeyword)}"/>"> <input
		type="hidden" name="page" value="<c:out value="${pageVO.page}"/>">
</form>




<script>
function editor_input(){editor.dangerouslyInsertHtml(decodeUnicode(document.getElementById("content").innerHTML));}
setTimeout(function(){editor_input();},200);
</script>
<script>
function decodeUnicode(unicodeString) {var r = /\\u([\d\w]{4})/gi;unicodeString = unicodeString.replace(r, function (match, grp) {
return String.fromCharCode(parseInt(grp, 16)); } ); return unescape(unicodeString);}
function encodeUnicode(convertString) {var unicodeString = ''; for (var i=0; i < convertString.length; i++) { var theUnicode = convertString.charCodeAt(i).toString(16).toUpperCase();
while (theUnicode.length < 4) { theUnicode = '0' + theUnicode; }
theUnicode = '\\u' + theUnicode; unicodeString += theUnicode; } return unicodeString;}
</script>
<script src="https://unpkg.com/@wangeditor/editor@latest/dist/index.js"></script>
<script>
const E = window.wangEditor;
E.i18nChangeLanguage('en');
const { createEditor, createToolbar } = window.wangEditor;
const editor = createEditor({
    selector: '#editor-container',
    config: {
    	MENU_CONF: {
    		fontFamily: {
    			    fontFamilyList: [
    			    	{ name: 'Noto Sans KR', value: 'Noto Sans KR' },
    			    	{ name: 'Malgun Gothic', value: 'Malgun Gothic' },
    			    	{ name: 'sans-serif', value: 'sans-serif' },
    			        'Arial',
    			        'Tahoma',
    			        'Verdana',
    			        { name: 'Tahoma', value: 'Tahoma' },
    			    ]
    			},
    			
    		uploadImage:{
   			
    					withCredentials: false,
    					metaWithUrl: true,
    					server: 'https://www.khenglish.kr/khadmin/image3',
    				    fieldName: 'file'
    				    
    			},
    			
    		fontSize:{
    		    fontSizeList: [
    		        '12px',
    		        '14px',
    		        '16px',
    		        '18px',
    		        '20px', 
    		        '30px',
    		        '40px',
    		    ]
    			},
    			
    		color:{
    			colors: ['#003458', '#ff7f00', '#355D42', '#964b00', '#0080ff', '#fff' , '#333']
    			},
    			
    		bgColor:{
    			colors: ['#003458', '#ff7f00', '#355D42', '#964b00', '#0080ff', '#fff' , '#333']
    			}
          },
		
      },
    mode: 'default', 
});
const toolbar = createToolbar({editor,selector: '#toolbar-container',config: {},mode: 'default', });
</script>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />


