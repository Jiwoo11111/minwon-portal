<c:set var="isEdit" value="${notice.noticeId > 0}"/>
<c:set var="pageTitle" value="${isEdit ? '공지사항 수정' : '공지사항 등록'}"/>
<c:set var="menu" value="notice"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head"><h2><c:out value="${pageTitle}"/></h2><span class="desc"><span class="req">*</span> 필수 입력</span></div>

<form action="${ctx}/admin/notice/${isEdit ? 'update' : 'insert'}.do" method="post" enctype="multipart/form-data">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>">
    <c:if test="${isEdit}"><input type="hidden" name="noticeId" value="${notice.noticeId}"></c:if>
    <table class="form-tbl">
        <tr><th><label for="title">제목 <span class="req">*</span></label></th>
            <td><input type="text" id="title" name="title" class="w-full" value="<c:out value='${notice.title}'/>" maxlength="200" required></td></tr>
        <tr><th><label for="content">내용 <span class="req">*</span></label></th>
            <td><textarea id="content" name="content" rows="14" maxlength="4000" required><c:out value="${notice.content}"/></textarea></td></tr>
        <c:if test="${not empty fileList}">
        <tr><th>기존 첨부</th>
            <td><c:forEach var="f" items="${fileList}">
                <label style="display:block"><input type="checkbox" name="deleteFileIds" value="${f.fileId}"> 삭제 · <c:out value="${f.orgFileNm}"/> <span class="muted">(${f.fileSizeText})</span></label>
            </c:forEach></td></tr>
        </c:if>
        <tr><th><label for="files">첨부파일</label></th>
            <td><input type="file" id="files" name="files" multiple data-max="3" data-allow="hwp,hwpx,pdf,jpg,jpeg,png,gif,xlsx,xls,docx,doc,pptx,txt,zip">
                <div class="help">hwp, pdf, 이미지, 오피스 문서 등 / 파일당 10MB, 최대 3개</div></td></tr>
    </table>
    <div class="btn-area">
        <a class="btn" href="javascript:history.back()">취소</a>
        <button type="submit" class="btn btn-primary">${isEdit ? '수정' : '등록'}</button>
    </div>
</form>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
