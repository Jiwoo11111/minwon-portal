<c:set var="pageTitle" value="접속 로그"/>
<c:set var="menu" value="admUser"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>접속 로그</h2><span class="desc"><a href="${ctx}/admin/user/list.do">← 회원관리</a></span></div>
<form id="searchForm" action="${ctx}/admin/user/loginLog.do" method="get" class="search-box">
    <input type="hidden" name="pageIndex" value="1">
    <select name="searchSuccessYn" title="성공여부">
        <option value="">전체</option>
        <option value="Y" ${searchVO.searchSuccessYn eq 'Y' ? 'selected' : ''}>성공</option>
        <option value="N" ${searchVO.searchSuccessYn eq 'N' ? 'selected' : ''}>실패</option>
    </select>
    <input type="text" name="searchKeyword" class="grow" value="<c:out value='${searchVO.searchKeyword}'/>" placeholder="아이디" maxlength="20">
    <button type="submit" class="btn btn-primary">검색</button>
</form>
<div class="list-info"><span>전체 <b>${paginationInfo.totalRecordCount}</b>건</span></div>
<table class="tbl">
    <thead><tr><th>번호</th><th>시도 아이디</th><th>접속 IP</th><th>일시</th><th>결과</th><th>실패 사유</th></tr></thead>
    <tbody>
    <c:forEach var="l" items="${resultList}">
        <tr>
            <td>${l.logId}</td>
            <td><c:out value="${l.userId}"/></td>
            <td><c:out value="${l.loginIp}"/></td>
            <td><fmt:formatDate value="${l.loginDt}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            <td>${l.successYn eq 'Y' ? '성공' : '<span class="yn-Y">실패</span>'}</td>
            <td class="left"><c:out value="${l.failReason}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty resultList}"><tr><td colspan="6" class="empty">접속 기록이 없습니다.</td></tr></c:if>
    </tbody>
</table>
<div class="paging"><ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="fn_link_page"/></div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
