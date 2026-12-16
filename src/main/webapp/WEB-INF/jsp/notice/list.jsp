<c:set var="pageTitle" value="공지사항"/>
<c:set var="menu" value="notice"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>공지사항</h2><span class="desc">민원창구 운영 관련 안내</span></div>

<form id="searchForm" action="${ctx}/notice/list.do" method="get" class="search-box">
    <input type="hidden" name="pageIndex" value="1">
    <label for="searchBgnDe">등록일</label>
    <input type="date" id="searchBgnDe" name="searchBgnDe" value="<c:out value='${searchVO.searchBgnDe}'/>"> ~
    <input type="date" name="searchEndDe" value="<c:out value='${searchVO.searchEndDe}'/>" title="종료일">
    <select name="searchCondition" title="검색조건">
        <option value="title" ${searchVO.searchCondition eq 'title' ? 'selected' : ''}>제목</option>
        <option value="content" ${searchVO.searchCondition eq 'content' ? 'selected' : ''}>내용</option>
        <option value="writer" ${searchVO.searchCondition eq 'writer' ? 'selected' : ''}>작성자</option>
    </select>
    <input type="text" name="searchKeyword" class="grow" value="<c:out value='${searchVO.searchKeyword}'/>" placeholder="검색어를 입력하세요" maxlength="50">
    <button type="submit" class="btn btn-primary">검색</button>
    <a class="btn" href="${ctx}/notice/list.do">초기화</a>
</form>

<div class="list-info">
    <span>전체 <b><fmt:formatNumber value="${paginationInfo.totalRecordCount}"/></b>건
        (${paginationInfo.currentPageNo} / ${paginationInfo.totalPageCount} 페이지)</span>
    <c:if test="${sessionScope.loginVO.admin}"><a class="btn btn-primary btn-sm" href="${ctx}/admin/notice/form.do">공지 등록</a></c:if>
</div>
<table class="tbl">
    <caption class="hidden">공지사항 목록</caption>
    <colgroup><col style="width:80px"><col><col style="width:110px"><col style="width:120px"><col style="width:80px"></colgroup>
    <thead><tr><th>번호</th><th>제목</th><th>작성자</th><th>등록일</th><th>조회</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${resultList}" varStatus="st">
        <tr>
            <td>${paginationInfo.totalRecordCount - (paginationInfo.currentPageNo - 1) * paginationInfo.recordCountPerPage - st.index}</td>
            <td class="left">
                <c:url var="viewUrl" value="/notice/view.do">
                    <c:param name="noticeId" value="${r.noticeId}"/>
                    <c:param name="pageIndex" value="${searchVO.pageIndex}"/>
                    <c:param name="searchCondition" value="${searchVO.searchCondition}"/>
                    <c:param name="searchKeyword" value="${searchVO.searchKeyword}"/>
                </c:url>
                <a href="${fn:escapeXml(viewUrl)}"><c:out value="${r.title}"/></a>
                <c:if test="${r.fileCnt > 0}"><span title="첨부파일">📎</span></c:if>
            </td>
            <td><c:out value="${r.regNm}"/></td>
            <td><fmt:formatDate value="${r.regDt}" pattern="yyyy-MM-dd"/></td>
            <td>${r.viewCnt}</td>
        </tr>
    </c:forEach>
    <c:if test="${empty resultList}"><tr><td colspan="5" class="empty">조회된 공지사항이 없습니다.</td></tr></c:if>
    </tbody>
</table>
<div class="paging"><ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="fn_link_page"/></div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
