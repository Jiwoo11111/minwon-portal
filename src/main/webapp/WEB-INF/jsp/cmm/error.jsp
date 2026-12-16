<%--
  공통 에러 화면. 스택트레이스나 SQL 등 내부 정보는 절대 출력하지 않는다.
  - 컨트롤러 예외 : GlobalExceptionHandler 가 errorStatus / errorMessage 를 넘김
  - 컨테이너 에러 : web.xml error-page (javax.servlet.error.status_code)
--%>
<c:set var="status" value="${not empty errorStatus ? errorStatus : requestScope['javax.servlet.error.status_code']}"/>
<c:if test="${empty status}"><c:set var="status" value="500"/></c:if>
<c:set var="pageTitle" value="오류"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="error-wrap box">
    <p class="code">${status}</p>
    <h2>
        <c:choose>
            <c:when test="${status eq 403}">접근 권한이 없습니다</c:when>
            <c:when test="${status eq 404}">페이지를 찾을 수 없습니다</c:when>
            <c:when test="${status eq 400 or status eq 405}">잘못된 요청입니다</c:when>
            <c:otherwise>요청을 처리하지 못했습니다</c:otherwise>
        </c:choose>
    </h2>
    <p>
        <c:choose>
            <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}"/></c:when>
            <c:when test="${status eq 403 and not empty requestScope['javax.servlet.error.message']}"><c:out value="${requestScope['javax.servlet.error.message']}"/></c:when>
            <c:when test="${status eq 404}">주소가 바뀌었거나 삭제된 페이지입니다.</c:when>
            <c:otherwise>잠시 후 다시 시도해 주세요. 문제가 계속되면 관리자에게 문의해 주세요.</c:otherwise>
        </c:choose>
    </p>
    <div class="btn-area">
        <a class="btn" href="javascript:history.back()">이전 화면</a>
        <a class="btn btn-primary" href="${ctx}/main.do">홈으로</a>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
