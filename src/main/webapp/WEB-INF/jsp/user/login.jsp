<c:set var="pageTitle" value="로그인"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="login-wrap">
    <div class="box">
        <h2>로그인</h2>
        <p class="sub">우리동네 민원창구에 오신 것을 환영합니다</p>
        <c:if test="${not empty message}"><div class="alert-msg"><c:out value="${message}"/></div></c:if>
        <form action="${ctx}/loginAction.do" method="post" autocomplete="off">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
            <input type="hidden" name="returnUrl" value="<c:out value='${returnUrl}'/>">
            <label for="userId" class="hidden">아이디</label>
            <input type="text" id="userId" name="userId" value="<c:out value='${userId}'/>" placeholder="아이디" maxlength="20" required autofocus>
            <label for="userPw" class="hidden">비밀번호</label>
            <input type="password" id="userPw" name="userPw" placeholder="비밀번호" maxlength="20" required>
            <button type="submit" class="btn btn-primary">로그인</button>
        </form>
        <div class="login-links">계정이 없으신가요? <a href="${ctx}/join.do"><b>회원가입</b></a></div>
    </div>
    <p class="muted" style="font-size:13px;text-align:center">비밀번호를 5회 연속 틀리면 계정이 잠깁니다. 시연용 계정은 README 를 참고하세요.</p>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
