<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

</div>

<script src="assets/js/jquery-1.11.2.min.js"
	type="text/javascript"></script>
<script src="assets/js/jquery.form.js"
	type="text/javascript"></script>
<script src="assets/js/jquery.easing.min.js"
	type="text/javascript"></script>
<script
	src="assets/plugins/bootstrap/js/bootstrap.min.js"
	type="text/javascript"></script>
<script src="assets/plugins/pace/pace.min.js"
	type="text/javascript"></script>
<script
	src="assets/plugins/perfect-scrollbar/perfect-scrollbar.min.js"
	type="text/javascript"></script>
<script
	src="assets/plugins/viewport/viewportchecker.js"
	type="text/javascript"></script>

<script
	src="assets/plugins/datepicker/js/datepicker.js"
	type="text/javascript"></script>
<script
	src="assets/plugins/inputmask/jquery.inputmask.bundle.min.js"
	type="text/javascript"></script>
<script
	src="assets/plugins/autonumeric/autoNumeric.js"
	type="text/javascript"></script>

<script src="assets/plugins/icheck/icheck.min.js" type="text/javascript"></script>

<script src="assets/js/scripts.js"
	type="text/javascript"></script>

<script
	src="assets/plugins/sparkline-chart/jquery.sparkline.min.js"
	type="text/javascript"></script>
<script src="assets/js/chart-sparkline.js"
	type="text/javascript"></script>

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

<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/toastr.js/latest/toastr.css"
	integrity="sha512-3pIirOrwegjM6erE5gPSwkUzO+3cTjpnV9lexlNZqvupR64iZBnOOTiiLPb9M36zpMScbmUNIcHUqKD47M719g=="
	crossorigin="anonymous" referrerpolicy="no-referrer" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/toastr.js/latest/toastr.min.js"
	integrity="sha512-VEd+nq25CkR676O+pLBnDW09R7VQX9Mdiij052gVCp5yVH3jGtH70Ho/UUv4mJDsEdTvqRCFZg0NKGiojGnUCw=="
	crossorigin="anonymous" referrerpolicy="no-referrer"></script>
<script type="text/javascript">
toastr.options = {
"closeButton" : false,
"debug" : false,
"newestOnTop" : false,
"progressBar" : true,
"positionClass" : "toast-top-right",
"preventDuplicates" : false,
"onclick" : null,
"showDuration" : "100",
"hideDuration" : "1400",
"timeOut" : "1500",
"extendedTimeOut" : "1000",
"showEasing" : "swing",
"hideEasing" : "linear",
"showMethod" : "fadeIn",
"hideMethod" : "fadeOut"
}
</script>

<script>
function toastralert(_a) {
toastr.options.preventDuplicates = true;
toastr.warning(_a);
}
</script>

</body>

</html>