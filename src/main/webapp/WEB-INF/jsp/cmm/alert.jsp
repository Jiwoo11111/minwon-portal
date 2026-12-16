<%-- 업무 규칙 위반 메시지를 띄우고 이전 화면으로 (입력값 유지) --%>
<!DOCTYPE html>
<html lang="ko">
<head><meta charset="UTF-8"><title>알림</title></head>
<body>
<div id="m" data-msg="<c:out value='${message}'/>"></div>
<script>
    alert(document.getElementById('m').getAttribute('data-msg'));
    history.back();
</script>
<noscript><p><c:out value="${message}"/></p><a href="javascript:history.back()">돌아가기</a></noscript>
</body>
</html>
