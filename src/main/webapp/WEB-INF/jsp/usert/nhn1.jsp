<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!doctype html>
<html lang="ko">
<head>
<script type="text/javascript" src="https://static.nid.naver.com/js/naverLogin_implicit-1.0.3.js" charset="utf-8"></script>
<script type="text/javascript" src="http://code.jquery.com/jquery-1.11.3.min.js"></script>
</head>
<body>
<script type="text/javascript">
  var naver_id_login = new naver_id_login("zr9WHolfnJ_0d95wClew", "https://www.khenglish.kr/nhn1");
  // 접근 토큰 값 출력
  //alert(naver_id_login.oauthParams.access_token);
  // 네이버 사용자 프로필 조회
  naver_id_login.get_naver_userprofile("naverSignInCallback()");
  // 네이버 사용자 프로필 조회 이후 프로필 정보를 처리할 callback function
  function naverSignInCallback() {
    document.f1.kkoemail.value = naver_id_login.getProfileData('email');
    //alert(naver_id_login.getProfileData('email'));
    //alert(naver_id_login.getProfileData('nickname'));
    //alert(naver_id_login.getProfileData('age'));
  }
  
</script>

<form name="f1" action="/khstudy/nhnsiteregist" method="post">
<input type="hidden" name="kkoemail" value="">
</form>
<script>
function gogo(){
  document.f1.kkoemail.value = naver_id_login.getProfileData('email');
  //alert(document.f1.kkoemail.value);
  document.f1.submit();
  }
  setTimeout(function() {
	  if ( document.f1.kkoemail.value != '' ) {
  gogo();
	  }
}, 1000);

</script>

</body>
</html>