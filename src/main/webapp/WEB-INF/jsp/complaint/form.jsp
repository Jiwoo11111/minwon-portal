<c:set var="pageTitle" value="민원 신청"/>
<c:set var="menu" value="cmplForm"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>민원 신청</h2><span class="desc"><span class="req">*</span> 필수 입력</span></div>
<div class="info-msg">신청하신 민원은 담당자 확인 후 <b>접수 → 처리중 → 완료</b> 순서로 처리되며, [내 민원 조회]에서 진행 상황을 확인할 수 있습니다.
    담당자가 접수하기 전(신청 상태)까지는 직접 취소할 수 있습니다.</div>
<form id="cmplForm" action="${ctx}/complaint/insert.do" method="post" enctype="multipart/form-data">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
    <table class="form-tbl">
        <tr><th>신청인</th><td><c:out value="${sessionScope.loginVO.userNm}"/> (<c:out value="${sessionScope.loginVO.userId}"/>)</td></tr>
        <tr><th><label for="cmplTypeCd">민원 유형 <span class="req">*</span></label></th>
            <td><select id="cmplTypeCd" name="cmplTypeCd" required>
                    <option value="">선택하세요</option>
                    <%-- 공통코드(CMPL_TYPE)에서 읽어 옴 : 유형이 늘어도 코드 관리 화면에서 추가만 하면 된다 --%>
                    <c:forEach var="t" items="${typeList}"><option value="${t.code}"><c:out value="${t.codeNm}"/></option></c:forEach>
                </select></td></tr>
        <tr><th><label for="title">제목 <span class="req">*</span></label></th>
            <td><input type="text" id="title" name="title" class="w-full" maxlength="200" required placeholder="예) 우리동 123번지 앞 가로등 고장"></td></tr>
        <tr><th><label for="content">내용 <span class="req">*</span></label></th>
            <td><textarea id="content" name="content" rows="12" maxlength="4000" required placeholder="민원 내용과 위치를 구체적으로 적어 주세요."></textarea></td></tr>
        <tr><th><label for="files">첨부파일</label></th>
            <td><input type="file" id="files" name="files" multiple data-max="3" data-allow="hwp,hwpx,pdf,jpg,jpeg,png,gif,xlsx,xls,docx,doc,pptx,txt,zip">
                <div class="help">현장 사진, 관련 문서 등 / hwp, pdf, jpg, png, xlsx 등 / 파일당 10MB, 최대 3개</div></td></tr>
    </table>
    <div class="btn-area">
        <a class="btn" href="${ctx}/main.do">취소</a>
        <button type="submit" class="btn btn-primary">신청하기</button>
    </div>
</form>
<script>
$('#cmplForm').on('submit', function (e) {
    if (!confirm('민원을 신청하시겠습니까?')) { e.preventDefault(); return; }
    $(this).find('button[type=submit]').prop('disabled', true);   // 중복 제출 방지
});
</script>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
