<c:set var="pageTitle" value="회원관리"/>
<c:set var="menu" value="admUser"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>회원관리</h2><span class="desc"><a href="${ctx}/admin/user/loginLog.do">접속 로그 보기 →</a></span></div>

<form id="searchForm" action="${ctx}/admin/user/list.do" method="get" class="search-box">
    <input type="hidden" name="pageIndex" value="1">
    <select name="searchLockYn" title="잠금여부">
        <option value="">전체</option>
        <option value="Y" ${searchVO.searchLockYn eq 'Y' ? 'selected' : ''}>잠긴 계정</option>
        <option value="N" ${searchVO.searchLockYn eq 'N' ? 'selected' : ''}>정상 계정</option>
    </select>
    <select name="searchCondition" title="검색조건">
        <option value="name" ${searchVO.searchCondition eq 'name' ? 'selected' : ''}>이름</option>
        <option value="id" ${searchVO.searchCondition eq 'id' ? 'selected' : ''}>아이디</option>
    </select>
    <input type="text" name="searchKeyword" class="grow" value="<c:out value='${searchVO.searchKeyword}'/>" maxlength="50">
    <button type="submit" class="btn btn-primary">검색</button>
</form>

<div class="list-info"><span>전체 <b>${paginationInfo.totalRecordCount}</b>명</span><span class="muted">개인정보는 마스킹되어 표시됩니다</span></div>
<table class="tbl">
    <thead><tr><th>아이디</th><th>이름</th><th>휴대전화</th><th>이메일</th><th>권한</th><th>실패횟수</th><th>잠금</th><th>최근 로그인</th><th>관리</th></tr></thead>
    <tbody>
    <c:forEach var="u" items="${resultList}">
        <tr>
            <td><c:out value="${u.userId}"/></td>
            <td><c:out value="${u.userNmMasked}"/></td>
            <td><c:out value="${u.telNoMasked}"/></td>
            <td><c:out value="${u.emailMasked}"/></td>
            <td>${u.authCd eq 'ADMIN' ? '관리자' : '사용자'}</td>
            <td>${u.loginFailCnt}</td>
            <td><span class="yn-${u.lockYn}">${u.lockYn eq 'Y' ? '잠김' : '-'}</span></td>
            <td><fmt:formatDate value="${u.lastLoginDt}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td>
                <c:if test="${u.lockYn eq 'Y' or u.loginFailCnt > 0}">
                    <form action="${ctx}/admin/user/unlock.do" method="post" data-confirm="잠금을 해제하고 실패 횟수를 초기화하시겠습니까?">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
                        <input type="hidden" name="userId" value="<c:out value='${u.userId}'/>">
                        <button type="submit" class="btn btn-sm">잠금 해제</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty resultList}"><tr><td colspan="9" class="empty">조회된 회원이 없습니다.</td></tr></c:if>
    </tbody>
</table>
<div class="paging"><ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="fn_link_page"/></div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
