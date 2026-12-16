<c:set var="pageTitle" value="민원 통계"/>
<c:set var="menu" value="admStat"/>
<%@ include file="/WEB-INF/jsp/cmm/layout/header.jspf" %>
<div class="page-head">
    <h2>민원 통계</h2>
    <form action="${ctx}/admin/stat/main.do" method="get">
        <select name="year" onchange="this.form.submit()" title="연도 선택">
            <c:forEach var="y" items="${yearList}"><option value="${y}" ${y eq year ? 'selected' : ''}>${y}년</option></c:forEach>
            <c:if test="${empty yearList}"><option>${year}년</option></c:if>
        </select>
    </form>
</div>

<div class="grid-4" style="margin-bottom:20px">
    <div class="kpi"><div class="label">${year}년 신청</div><div class="value"><fmt:formatNumber value="${total}"/> <small>건</small></div></div>
    <c:forEach var="s" items="${byStatus}">
        <c:if test="${s.code eq 'S04'}"><div class="kpi"><div class="label">완료</div><div class="value">${s.cnt} <small>건</small></div></div></c:if>
        <c:if test="${s.code eq 'S05'}"><div class="kpi"><div class="label">반려</div><div class="value">${s.cnt} <small>건</small></div></div></c:if>
    </c:forEach>
    <div class="kpi"><div class="label">평균 처리기간 (완료 기준)</div><div class="value">${avgDays} <small>일</small></div></div>
</div>

<div class="grid-2">
    <section class="box"><h3>월별 신청 건수</h3><div class="chart-box"><canvas id="monthlyChart"></canvas></div></section>
    <section class="box"><h3>유형별 신청 건수</h3><div class="chart-box"><canvas id="typeChart"></canvas></div></section>
</div>

<section class="box">
    <h3>유형별 현황</h3>
    <table class="tbl">
        <thead><tr><th>민원유형</th><th>신청 건수</th><th>평균 처리기간(일, 완료 기준)</th></tr></thead>
        <tbody>
        <c:forEach var="t" items="${byType}">
            <tr><td><c:out value="${t.label}"/></td><td>${t.cnt}</td><td>${t.cnt > 0 ? t.avgDays : '-'}</td></tr>
        </c:forEach>
        </tbody>
    </table>
    <h3 style="margin-top:22px">상태별 현황</h3>
    <table class="tbl">
        <thead><tr><c:forEach var="s" items="${byStatus}"><th><c:out value="${s.label}"/></th></c:forEach></tr></thead>
        <tbody><tr><c:forEach var="s" items="${byStatus}"><td>${s.cnt}</td></c:forEach></tr></tbody>
    </table>
</section>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
(function () {
    if (typeof Chart === 'undefined') { return; }   // 폐쇄망 등으로 CDN 접근 불가 시 표만 표시
    var monthly = ${monthlyJson};
    var byType = ${typeJson};
    var navy = '#1b3a6b';
    new Chart(document.getElementById('monthlyChart'), {
        type: 'bar',
        data: { labels: monthly.map(function (m) { return m.label; }),
                datasets: [{ label: '신청 건수', data: monthly.map(function (m) { return m.cnt; }), backgroundColor: navy, borderRadius: 4 }] },
        options: { maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
    });
    new Chart(document.getElementById('typeChart'), {
        type: 'doughnut',
        data: { labels: byType.map(function (t) { return t.label; }),
                datasets: [{ data: byType.map(function (t) { return t.cnt; }),
                             backgroundColor: ['#1b3a6b', '#2c6bb8', '#5b9bd5', '#9cc3e6', '#c9ddf0'] }] },
        options: { maintainAspectRatio: false, plugins: { legend: { position: 'right' } } }
    });
})();
</script>
<%@ include file="/WEB-INF/jsp/cmm/layout/footer.jspf" %>
