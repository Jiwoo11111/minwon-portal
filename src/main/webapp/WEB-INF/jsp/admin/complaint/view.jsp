<c:set var="pageTitle" value="민원 처리"/>
<c:set var="menu" value="admComplaint"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>민원 처리</h2></div>

<table class="tbl-view" style="margin-bottom:16px">
    <tr><th>신청인</th><td><c:out value="${complaint.userNm}"/> (<c:out value="${complaint.userId}"/>)</td>
        <th>연락처</th><td><c:out value="${complaint.telNo}"/> / <c:out value="${complaint.email}"/></td></tr>
</table>
<p class="muted" style="font-size:13px;margin:-8px 0 12px">※ 상세 화면에서는 민원 처리를 위해 연락처 원문을 표시합니다. (목록·엑셀은 마스킹)</p>

<%@ include file="/WEB-INF/jsp/complaint/detailPart.jspf" %>

<c:choose>
    <c:when test="${not empty nextStatusList}">
        <section class="box">
            <h3>상태 변경</h3>
            <form id="statusForm" action="${ctx}/admin/complaint/changeStatus.do" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
                <input type="hidden" name="cmplId" value="${complaint.cmplId}">
                <table class="form-tbl">
                    <tr><th>현재 상태</th><td><span class="badge s-${complaint.statusCd}"><c:out value="${complaint.statusNm}"/></span></td></tr>
                    <tr><th><label for="toStatus">변경할 상태 <span class="req">*</span></label></th>
                        <td><select id="toStatus" name="toStatus" required>
                            <option value="">선택</option>
                            <c:forEach var="n" items="${nextStatusList}"><option value="${n.code}"><c:out value="${n.codeNm}"/></option></c:forEach>
                        </select></td></tr>
                    <tr><th><label for="procText" id="procLabel">처리 메모</label></th>
                        <td><textarea id="procText" name="procText" rows="6" maxlength="1000"></textarea>
                            <div class="help" id="procHelp">접수/처리중: 처리 메모(선택) · 완료: 민원인에게 보낼 답변(필수) · 반려: 반려 사유(필수)</div></td></tr>
                </table>
                <div class="btn-area right"><button type="submit" class="btn btn-primary">상태 변경</button></div>
            </form>
        </section>
    </c:when>
    <c:otherwise><div class="info-msg">처리가 종료된 민원입니다. (완료/반려 상태는 변경할 수 없습니다)</div></c:otherwise>
</c:choose>

<div class="btn-area"><a class="btn" href="${ctx}/admin/complaint/list.do">목록</a></div>
<script>
$(function () {
    var labels = { S04: '답변 (필수)', S05: '반려 사유 (필수)' };
    $('#toStatus').on('change', function () {
        $('#procLabel').text(labels[this.value] || '처리 메모');
    });
    $('#statusForm').on('submit', function (e) {
        var to = $('#toStatus').val();
        if ((to === 'S04' || to === 'S05') && !$.trim($('#procText').val())) {
            alert(to === 'S05' ? '반려 사유를 입력해 주세요.' : '답변을 입력해 주세요.');
            e.preventDefault(); return;
        }
        if (!confirm('[' + $('#toStatus option:selected').text() + '] 상태로 변경하시겠습니까?')) e.preventDefault();
    });
});
</script>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
