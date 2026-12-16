<c:set var="pageTitle" value="민원 상세"/>
<c:set var="menu" value="cmplMy"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>민원 상세</h2></div>
<%@ include file="/WEB-INF/jsp/complaint/detailPart.jspf" %>
<div class="btn-area between">
    <a class="btn" href="${ctx}/complaint/myList.do">목록</a>
    <c:if test="${complaint.statusCd eq 'S01' and complaint.userId eq sessionScope.loginVO.userId}">
        <form action="${ctx}/complaint/cancel.do" method="post" data-confirm="민원 신청을 취소하시겠습니까?">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
            <input type="hidden" name="cmplId" value="${complaint.cmplId}">
            <button type="submit" class="btn btn-danger">신청 취소</button>
        </form>
    </c:if>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
