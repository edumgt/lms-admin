<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!doctype html>
<html lang="ko">
<head>

</head>
<body>
<form name="f1" action="/khstudy/kkositeregist" method="post">
<input type="hidden" name="kkoemail" value="${sessionScope.KAKAOINFO}">
<input type="hidden" name="kkoid" value="${sessionScope.KAKAOID}">
</form>
<script>
document.f1.submit();
</script>
</body>
</html>