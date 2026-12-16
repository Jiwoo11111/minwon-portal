<c:set var="pageTitle" value="공통코드 관리"/>
<c:set var="menu" value="admCode"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2>공통코드 관리</h2><span class="desc">민원유형·처리상태 등 화면 선택값을 코드로 관리 (삭제 대신 사용여부 N)</span></div>
<c:set var="csrf"><input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>"></c:set>

<div class="code-layout">
    <section class="box">
        <h3>코드 그룹</h3>
        <table class="tbl">
            <thead><tr><th>그룹코드</th><th>그룹명</th><th>코드수</th><th>사용</th></tr></thead>
            <tbody>
            <c:forEach var="g" items="${groupList}">
                <tr class="${g.groupCd eq group.groupCd ? 'selected' : ''}">
                    <td class="left"><a href="${ctx}/admin/code/list.do?groupCd=${g.groupCd}"><b><c:out value="${g.groupCd}"/></b></a></td>
                    <td class="left"><c:out value="${g.groupNm}"/></td>
                    <td>${g.codeCnt}</td>
                    <td>${g.useYn}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <h3 style="margin-top:20px">그룹 ${empty group ? '추가' : '수정'}</h3>
        <form action="${ctx}/admin/code/saveGroup.do" method="post">
            ${csrf}
            <input type="hidden" name="mode" value="${empty group ? 'insert' : 'update'}">
            <table class="form-tbl">
                <tr><th>그룹코드</th><td>
                    <c:choose>
                        <c:when test="${empty group}"><input type="text" name="groupCd" maxlength="20" required placeholder="예) AREA_CD" class="w-full"></c:when>
                        <c:otherwise><input type="hidden" name="groupCd" value="<c:out value='${group.groupCd}'/>"><c:out value="${group.groupCd}"/></c:otherwise>
                    </c:choose></td></tr>
                <tr><th>그룹명</th><td><input type="text" name="groupNm" value="<c:out value='${group.groupNm}'/>" maxlength="100" required class="w-full"></td></tr>
                <tr><th>설명</th><td><input type="text" name="groupDc" value="<c:out value='${group.groupDc}'/>" maxlength="200" class="w-full"></td></tr>
                <tr><th>사용</th><td><select name="useYn"><option value="Y">Y</option><option value="N" ${group.useYn eq 'N' ? 'selected' : ''}>N</option></select></td></tr>
            </table>
            <div class="btn-area right">
                <c:if test="${not empty group}"><a class="btn" href="${ctx}/admin/code/list.do">새 그룹</a></c:if>
                <button type="submit" class="btn btn-primary">저장</button>
            </div>
        </form>
    </section>

    <section class="box">
        <c:choose>
            <c:when test="${empty group}"><p class="muted">왼쪽에서 코드 그룹을 선택하세요.</p></c:when>
            <c:otherwise>
                <h3><c:out value="${group.groupNm}"/> <span class="muted" style="font-size:14px">(<c:out value="${group.groupCd}"/>)</span></h3>
                <table class="tbl">
                    <thead><tr><th style="width:110px">코드</th><th>코드명</th><th style="width:80px">정렬</th><th style="width:80px">사용</th><th style="width:80px"></th></tr></thead>
                    <tbody>
                    <%-- <tr> 안에 <form> 을 직접 넣으면 HTML 규칙 위반이라, 입력칸에 form 속성을 줘서 연결한다 --%>
                    <c:forEach var="cd" items="${codeList}" varStatus="st">
                        <tr>
                            <td><b><c:out value="${cd.code}"/></b></td>
                            <td><input type="text" name="codeNm" form="cf${st.index}" value="<c:out value='${cd.codeNm}'/>" maxlength="100" required title="코드명"></td>
                            <td><input type="number" name="sortOrd" form="cf${st.index}" value="${cd.sortOrd}" min="0" max="999" title="정렬순서"></td>
                            <td><select name="useYn" form="cf${st.index}" title="사용여부"><option value="Y">Y</option><option value="N" ${cd.useYn eq 'N' ? 'selected' : ''}>N</option></select></td>
                            <td>
                                <form id="cf${st.index}" action="${ctx}/admin/code/saveCode.do" method="post">
                                    ${csrf}
                                    <input type="hidden" name="mode" value="update">
                                    <input type="hidden" name="groupCd" value="<c:out value='${cd.groupCd}'/>">
                                    <input type="hidden" name="code" value="<c:out value='${cd.code}'/>">
                                    <button type="submit" class="btn btn-sm">수정</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <tr style="background:#fafbfd">
                        <td><input type="text" name="code" form="cfNew" maxlength="20" required placeholder="신규코드" title="코드"></td>
                        <td><input type="text" name="codeNm" form="cfNew" maxlength="100" required placeholder="코드명" title="코드명"></td>
                        <td><input type="number" name="sortOrd" form="cfNew" value="${fn:length(codeList) + 1}" min="0" max="999" title="정렬순서"></td>
                        <td><select name="useYn" form="cfNew" title="사용여부"><option value="Y">Y</option><option value="N">N</option></select></td>
                        <td>
                            <form id="cfNew" action="${ctx}/admin/code/saveCode.do" method="post">
                                ${csrf}
                                <input type="hidden" name="mode" value="insert">
                                <input type="hidden" name="groupCd" value="<c:out value='${group.groupCd}'/>">
                                <button type="submit" class="btn btn-primary btn-sm">추가</button>
                            </form>
                        </td>
                    </tr>
                    </tbody>
                </table>
                <p class="muted" style="font-size:13px">※ 코드값은 데이터에 저장되어 있으므로 변경·삭제할 수 없고, 사용여부를 N 으로 바꾸면 신청 화면 선택지에서 빠집니다.</p>
            </c:otherwise>
        </c:choose>
    </section>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
