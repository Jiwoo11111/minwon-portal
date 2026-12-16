<c:set var="pageTitle" value="마이페이지"/>
<c:set var="menu" value="mypage"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>마이페이지</h2></div>
<div class="grid-2">
    <section class="box">
        <h3>회원정보 수정</h3>
        <form action="${ctx}/mypage/update.do" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
            <table class="form-tbl">
                <tr><th>아이디</th><td><c:out value="${user.userId}"/></td></tr>
                <tr><th>이름</th><td><c:out value="${user.userNm}"/></td></tr>
                <tr><th><label for="telNo">휴대전화</label></th>
                    <td><input type="text" id="telNo" name="telNo" value="<c:out value='${user.telNo}'/>" placeholder="010-1234-5678" maxlength="13"></td></tr>
                <tr><th><label for="email">이메일</label></th>
                    <td><input type="email" id="email" name="email" value="<c:out value='${user.email}'/>" maxlength="100" class="w-full"></td></tr>
                <tr><th>가입일</th><td><fmt:formatDate value="${user.regDt}" pattern="yyyy-MM-dd"/></td></tr>
            </table>
            <div class="btn-area right"><button type="submit" class="btn btn-primary">저장</button></div>
        </form>
    </section>
    <section class="box">
        <h3>비밀번호 변경</h3>
        <form action="${ctx}/mypage/password.do" method="post" autocomplete="off">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
            <table class="form-tbl">
                <tr><th><label for="currentPw">현재 비밀번호</label></th><td><input type="password" id="currentPw" name="currentPw" maxlength="20" required></td></tr>
                <tr><th><label for="newPw">새 비밀번호</label></th><td><input type="password" id="newPw" name="newPw" maxlength="20" required>
                    <div class="help">영문, 숫자, 특수문자 포함 8~20자</div></td></tr>
                <tr><th><label for="newPwConfirm">새 비밀번호 확인</label></th><td><input type="password" id="newPwConfirm" name="newPwConfirm" maxlength="20" required></td></tr>
            </table>
            <div class="btn-area right"><button type="submit" class="btn btn-primary">변경</button></div>
        </form>
    </section>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
