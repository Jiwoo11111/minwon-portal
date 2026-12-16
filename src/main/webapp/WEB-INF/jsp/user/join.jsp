<c:set var="pageTitle" value="회원가입"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>회원가입</h2><span class="desc"><span class="req">*</span> 필수 입력</span></div>
<c:if test="${not empty message}"><div class="alert-msg"><c:out value="${message}"/></div></c:if>
<form id="joinForm" action="${ctx}/joinAction.do" method="post" autocomplete="off">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
    <table class="form-tbl">
        <tr>
            <th><label for="userId">아이디 <span class="req">*</span></label></th>
            <td>
                <input type="text" id="userId" name="userId" value="<c:out value='${userVO.userId}'/>" maxlength="20" required>
                <button type="button" id="btnIdCheck" class="btn btn-sm">중복확인</button>
                <span id="idCheckMsg" style="font-size:13px;margin-left:6px"></span>
                <div class="help">영문 소문자로 시작, 영문 소문자/숫자 4~20자</div>
            </td>
        </tr>
        <tr>
            <th><label for="userPw">비밀번호 <span class="req">*</span></label></th>
            <td><input type="password" id="userPw" name="userPw" maxlength="20" required>
                <div class="help">영문, 숫자, 특수문자를 모두 포함해 8~20자</div></td>
        </tr>
        <tr>
            <th><label for="userPwConfirm">비밀번호 확인 <span class="req">*</span></label></th>
            <td><input type="password" id="userPwConfirm" name="userPwConfirm" maxlength="20" required></td>
        </tr>
        <tr>
            <th><label for="userNm">이름 <span class="req">*</span></label></th>
            <td><input type="text" id="userNm" name="userNm" value="<c:out value='${userVO.userNm}'/>" maxlength="50" required></td>
        </tr>
        <tr>
            <th><label for="telNo">휴대전화</label></th>
            <td><input type="text" id="telNo" name="telNo" value="<c:out value='${userVO.telNo}'/>" placeholder="010-1234-5678" maxlength="13"></td>
        </tr>
        <tr>
            <th><label for="email">이메일</label></th>
            <td><input type="email" id="email" name="email" value="<c:out value='${userVO.email}'/>" maxlength="100" style="width:320px"></td>
        </tr>
    </table>
    <div class="info-msg" style="margin-top:16px">수집한 개인정보(이름, 연락처)는 민원 처리 결과 안내 목적으로만 사용되며, 목록 화면에서는 마스킹되어 표시됩니다.</div>
    <div class="btn-area">
        <a class="btn" href="${ctx}/main.do">취소</a>
        <button type="submit" class="btn btn-primary">가입하기</button>
    </div>
</form>
<script>
$(function () {
    var checkedId = null;
    $('#btnIdCheck').on('click', function () {
        var id = $.trim($('#userId').val());
        if (!id) { alert('아이디를 입력해 주세요.'); return; }
        $.getJSON('${ctx}/idCheck.do', { userId: id }, function (res) {
            $('#idCheckMsg').text(res.message).css('color', res.usable ? '#1d7a45' : '#c0392b');
            checkedId = res.usable ? id : null;
        });
    });
    $('#userId').on('input', function () { checkedId = null; $('#idCheckMsg').text(''); });
    $('#joinForm').on('submit', function (e) {
        if (checkedId !== $.trim($('#userId').val())) { alert('아이디 중복확인을 해 주세요.'); e.preventDefault(); return; }
        if ($('#userPw').val() !== $('#userPwConfirm').val()) { alert('비밀번호 확인이 일치하지 않습니다.'); e.preventDefault(); }
    });
});
</script>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
