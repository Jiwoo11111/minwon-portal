<c:set var="pageTitle" value="홈"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>

<section class="hero">
    <div>
        <h2>생활 속 불편, 온라인으로 신청하세요</h2>
        <p>도로·환경·주택·복지 민원을 신청하고 처리 과정을 실시간으로 확인할 수 있습니다.</p>
    </div>
    <c:choose>
        <c:when test="${sessionScope.loginVO.admin}"><a class="btn btn-lg" href="${ctx}/admin/complaint/list.do">민원 처리하러 가기</a></c:when>
        <c:otherwise><a class="btn btn-lg" href="${ctx}/complaint/form.do">민원 신청하기</a></c:otherwise>
    </c:choose>
</section>

<div class="grid-2">
    <section class="box">
        <h3>공지사항 <a class="btn btn-sm" style="float:right" href="${ctx}/notice/list.do">더보기</a></h3>
        <ul class="simple-list">
            <c:forEach var="n" items="${noticeList}">
                <li><a href="${ctx}/notice/view.do?noticeId=${n.noticeId}"><c:out value="${n.title}"/></a>
                    <span><fmt:formatDate value="${n.regDt}" pattern="yyyy-MM-dd"/></span></li>
            </c:forEach>
            <c:if test="${empty noticeList}"><li class="muted">등록된 공지사항이 없습니다.</li></c:if>
        </ul>
    </section>

    <section class="box">
        <c:choose>
            <c:when test="${not empty statusList}">
                <h3>나의 민원 현황</h3>
                <div class="status-cards">
                    <c:forEach var="s" items="${statusList}">
                        <a href="${ctx}/complaint/myList.do?searchStatusCd=${s.code}">
                            <b>${empty myStatusCount[s.code] ? 0 : myStatusCount[s.code]}</b>
                            <span><c:out value="${s.codeNm}"/></span>
                        </a>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <h3>민원 처리 절차</h3>
                <ol class="step">
                    <li><b>STEP 1</b>신청</li>
                    <li><b>STEP 2</b>접수</li>
                    <li><b>STEP 3</b>처리중</li>
                    <li><b>STEP 4</b>완료</li>
                </ol>
                <p class="muted" style="font-size:14px;margin:14px 0 0">· 소관이 아니거나 내용이 불명확한 민원은 사유와 함께 반려될 수 있습니다.<br>
                    · 처리 과정은 [내 민원 조회]에서 단계별 이력으로 확인할 수 있습니다.</p>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
