<c:set var="pageTitle" value="내 민원 조회"/>
<c:set var="menu" value="cmplMy"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>내 민원 조회</h2><span class="desc">내가 신청한 민원의 처리 상태</span></div>

<form id="searchForm" action="${ctx}/complaint/myList.do" method="get" class="search-box">
    <input type="hidden" name="pageIndex" value="1">
    <select name="searchStatusCd" title="처리상태">
        <option value="">전체 상태</option>
        <c:forEach var="s" items="${statusList}">
            <option value="${s.code}" ${searchVO.searchStatusCd eq s.code ? 'selected' : ''}><c:out value="${s.codeNm}"/></option>
        </c:forEach>
    </select>
    <input type="text" name="searchKeyword" class="grow" value="<c:out value='${searchVO.searchKeyword}'/>" placeholder="제목 검색" maxlength="50">
    <button type="submit" class="btn btn-primary">검색</button>
    <a class="btn" href="${ctx}/complaint/form.do">+ 새 민원 신청</a>
</form>

<div class="list-info"><span>전체 <b>${paginationInfo.totalRecordCount}</b>건</span></div>
<table class="tbl">
    <caption class="hidden">내 민원 목록</caption>
    <colgroup><col style="width:100px"><col style="width:120px"><col><col style="width:110px"><col style="width:120px"><col style="width:120px"></colgroup>
    <thead><tr><th>민원번호</th><th>유형</th><th>제목</th><th>처리상태</th><th>신청일</th><th>처리일</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${resultList}">
        <tr>
            <td>${r.cmplId}</td>
            <td><c:out value="${r.cmplTypeNm}"/></td>
            <td class="left"><a href="${ctx}/complaint/view.do?cmplId=${r.cmplId}"><c:out value="${r.title}"/></a>
                <c:if test="${r.fileCnt > 0}"><span title="첨부파일">📎</span></c:if></td>
            <td><span class="badge s-${r.statusCd}"><c:out value="${r.statusNm}"/></span></td>
            <td><fmt:formatDate value="${r.regDt}" pattern="yyyy-MM-dd"/></td>
            <td><fmt:formatDate value="${r.endDt}" pattern="yyyy-MM-dd"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty resultList}"><tr><td colspan="6" class="empty">신청한 민원이 없습니다.</td></tr></c:if>
    </tbody>
</table>
<div class="paging"><ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="fn_link_page"/></div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
