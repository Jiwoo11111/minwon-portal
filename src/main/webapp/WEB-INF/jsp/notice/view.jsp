<c:set var="pageTitle" value="공지사항"/>
<c:set var="menu" value="notice"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>공지사항</h2></div>

<div class="view-title"><c:out value="${notice.title}"/></div>
<div class="view-meta">
    <span>작성자 <c:out value="${notice.regNm}"/></span>
    <span>등록일 <fmt:formatDate value="${notice.regDt}" pattern="yyyy-MM-dd HH:mm"/></span>
    <c:if test="${not empty notice.modDt}"><span>수정일 <fmt:formatDate value="${notice.modDt}" pattern="yyyy-MM-dd HH:mm"/></span></c:if>
    <span>조회 ${notice.viewCnt}</span>
</div>
<%-- XSS 방지 : 먼저 HTML 이스케이프 후 줄바꿈만 <br> 로 바꾼다 (순서가 바뀌면 안 됨) --%>
<div class="view-body">${fn:replace(fn:escapeXml(notice.content), LF, '<br>')}</div>
<c:if test="${not empty fileList}">
    <table class="tbl-view"><tr><th>첨부파일</th><td>
        <ul class="file-list">
            <c:forEach var="f" items="${fileList}">
                <li><a href="${ctx}/file/download.do?fileId=${f.fileId}"><c:out value="${f.orgFileNm}"/></a> <span class="muted">(${f.fileSizeText})</span></li>
            </c:forEach>
        </ul>
    </td></tr></table>
</c:if>

<div class="btn-area between">
    <c:url var="listUrl" value="/notice/list.do">
        <c:param name="pageIndex" value="${searchVO.pageIndex}"/>
        <c:param name="searchCondition" value="${searchVO.searchCondition}"/>
        <c:param name="searchKeyword" value="${searchVO.searchKeyword}"/>
    </c:url>
    <a class="btn" href="${fn:escapeXml(listUrl)}">목록</a>
    <c:if test="${sessionScope.loginVO.admin}">
        <span>
            <a class="btn" href="${ctx}/admin/notice/form.do?noticeId=${notice.noticeId}">수정</a>
            <form action="${ctx}/admin/notice/delete.do" method="post" class="inline" data-confirm="이 공지사항을 삭제하시겠습니까?">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
                <input type="hidden" name="noticeId" value="${notice.noticeId}">
                <button type="submit" class="btn btn-danger">삭제</button>
            </form>
        </span>
    </c:if>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
