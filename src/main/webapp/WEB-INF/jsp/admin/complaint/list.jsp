<c:set var="pageTitle" value="민원관리"/>
<c:set var="menu" value="admComplaint"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>민원관리</h2><span class="desc">접수 · 처리 · 답변</span></div>

<form id="searchForm" action="${ctx}/admin/complaint/list.do" method="get" class="search-box">
    <input type="hidden" name="pageIndex" value="1">
    <select name="searchStatusCd" title="처리상태">
        <option value="">전체 상태</option>
        <c:forEach var="s" items="${statusList}"><option value="${s.code}" ${searchVO.searchStatusCd eq s.code ? 'selected' : ''}><c:out value="${s.codeNm}"/></option></c:forEach>
    </select>
    <select name="searchTypeCd" title="민원유형">
        <option value="">전체 유형</option>
        <c:forEach var="t" items="${typeList}"><option value="${t.code}" ${searchVO.searchTypeCd eq t.code ? 'selected' : ''}><c:out value="${t.codeNm}"/></option></c:forEach>
    </select>
    <input type="date" name="searchBgnDe" value="<c:out value='${searchVO.searchBgnDe}'/>" title="신청일 시작"> ~
    <input type="date" name="searchEndDe" value="<c:out value='${searchVO.searchEndDe}'/>" title="신청일 종료">
    <select name="searchCondition" title="검색조건">
        <option value="title" ${searchVO.searchCondition eq 'title' ? 'selected' : ''}>제목</option>
        <option value="content" ${searchVO.searchCondition eq 'content' ? 'selected' : ''}>내용</option>
        <option value="writer" ${searchVO.searchCondition eq 'writer' ? 'selected' : ''}>신청인(정확히)</option>
    </select>
    <input type="text" name="searchKeyword" class="grow" value="<c:out value='${searchVO.searchKeyword}'/>" maxlength="50" placeholder="검색어">
    <select name="sortKey" title="정렬" onchange="this.form.submit()">
        <option value="recent" ${searchVO.sortKey eq 'recent' ? 'selected' : ''}>최신순</option>
        <option value="old" ${searchVO.sortKey eq 'old' ? 'selected' : ''}>오래된순</option>
        <option value="status" ${searchVO.sortKey eq 'status' ? 'selected' : ''}>상태순</option>
        <option value="title" ${searchVO.sortKey eq 'title' ? 'selected' : ''}>제목순</option>
    </select>
    <button type="submit" class="btn btn-primary">검색</button>
    <a class="btn" href="${ctx}/admin/complaint/list.do">초기화</a>
</form>

<div class="list-info">
    <span>전체 <b><fmt:formatNumber value="${paginationInfo.totalRecordCount}"/></b>건</span>
    <a class="btn btn-sm" href="${ctx}/admin/complaint/excel.do">엑셀 다운로드</a>
</div>
<table class="tbl">
    <caption class="hidden">민원 목록</caption>
    <colgroup><col style="width:90px"><col style="width:110px"><col><col style="width:90px"><col style="width:100px"><col style="width:140px"><col style="width:110px"></colgroup>
    <thead><tr><th>민원번호</th><th>유형</th><th>제목</th><th>신청인</th><th>상태</th><th>신청일시</th><th>처리종료</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${resultList}">
        <c:url var="viewUrl" value="/admin/complaint/view.do"><c:param name="cmplId" value="${r.cmplId}"/></c:url>
        <tr>
            <td>${r.cmplId}</td>
            <td><c:out value="${r.cmplTypeNm}"/></td>
            <td class="left"><a href="${fn:escapeXml(viewUrl)}"><c:out value="${r.title}"/></a>
                <c:if test="${r.fileCnt > 0}"><span title="첨부파일">📎</span></c:if></td>
            <%-- 목록에서는 개인정보 마스킹 --%>
            <td><c:out value="${r.userNmMasked}"/></td>
            <td><span class="badge s-${r.statusCd}"><c:out value="${r.statusNm}"/></span></td>
            <td><fmt:formatDate value="${r.regDt}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td><fmt:formatDate value="${r.endDt}" pattern="yyyy-MM-dd"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty resultList}"><tr><td colspan="7" class="empty">조회된 민원이 없습니다.</td></tr></c:if>
    </tbody>
</table>
<div class="paging"><ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="fn_link_page"/></div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
