<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Dashboard · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>Dashboard</h2></div>
            <div class="kpi-grid">
                <div class="kpi"><div class="n">${requestScope.BOOKS}</div><div class="l">Books in catalog</div></div>
                <div class="kpi"><div class="n">${requestScope.MEMBERS}</div><div class="l">Active members</div></div>
                <div class="kpi"><div class="n">${requestScope.OPEN_LOANS}</div><div class="l">Books on loan</div></div>
                <div class="kpi ${requestScope.OVERDUE > 0 ? 'warn' : ''}"><div class="n">${requestScope.OVERDUE}</div><div class="l">Overdue loans</div></div>
                <div class="kpi"><div class="n">${requestScope.PENDING}</div><div class="l">Orders to confirm</div></div>
                <div class="kpi ${requestScope.FINES_DUE > 0 ? 'warn' : ''}"><div class="n"><fmt:formatNumber value="${requestScope.FINES_DUE}" pattern="#,##0"/> ₫</div><div class="l">Unpaid late fees</div></div>
                <div class="kpi"><div class="n"><fmt:formatNumber value="${requestScope.REVENUE}" pattern="#,##0"/> ₫</div><div class="l">Revenue this month</div></div>
            </div>

            <div class="row">
                <div class="col-md-7">
                    <div class="panel"><h3>Revenue, last 6 months</h3><div class="chart-box"><canvas id="revChart"></canvas></div></div>
                </div>
                <div class="col-md-5">
                    <div class="panel"><h3>Most borrowed books</h3><div class="chart-box"><canvas id="topChart"></canvas></div></div>
                </div>
            </div>

            <div class="row">
                <div class="col-md-6">
                    <div class="panel">
                        <h3>Overdue loans</h3>
                        <c:choose>
                            <c:when test="${empty requestScope.OVERDUE_LIST}"><p class="sub">Nothing is overdue.</p></c:when>
                            <c:otherwise>
                                <table class="table">
                                    <thead><tr><th>Member</th><th>Book</th><th>Due</th><th>Late</th></tr></thead>
                                                <c:forEach var="r" items="${requestScope.OVERDUE_LIST}">
                                        <tr>
                                            <td><c:out value="${r[0]}"/></td><td><c:out value="${r[1]}"/></td>
                                            <td><c:out value="${r[2]}"/></td><td><strong style="color:var(--red)">${r[3]} days</strong></td>
                                        </tr>
                                    </c:forEach>
                                </table>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="panel">
                        <h3>Running low on stock</h3>
                        <c:choose>
                            <c:when test="${empty requestScope.LOW_STOCK}"><p class="sub">All books have enough copies to sell.</p></c:when>
                            <c:otherwise>
                                <table class="table">
                                    <thead><tr><th>Book</th><th>To sell</th><th>To lend</th></tr></thead>
                                                <c:forEach var="r" items="${requestScope.LOW_STOCK}">
                                        <tr>
                                            <td><c:out value="${r[0]}"/></td>
                                            <td><span class="label ${r[1] == '0' ? 'label-danger' : 'label-warning'}">${r[1]}</span></td>
                                            <td>${r[2]}</td>
                                        </tr>
                                    </c:forEach>
                                </table>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>
        <script src="scripts/chart.umd.min.js"></script>
        <script>
            new Chart(document.getElementById('revChart'), {
                type: 'bar',
                data: {labels: ${requestScope.REV_LABELS},
                    datasets: [{label: 'Revenue (VND)', data: ${requestScope.REV_VALUES}, backgroundColor: '#E8590C', borderRadius: 6}]},
                options: {maintainAspectRatio: false, plugins: {legend: {display: false}},
                    scales: {y: {beginAtZero: true, ticks: {callback: function (v) {
                                    return v.toLocaleString('en-US');
                                }}}}}
            });
            new Chart(document.getElementById('topChart'), {
                type: 'bar',
                data: {labels: ${requestScope.TOP_LABELS},
                    datasets: [{label: 'Loans', data: ${requestScope.TOP_VALUES}, backgroundColor: '#0066B3', borderRadius: 6}]},
                options: {indexAxis: 'y', maintainAspectRatio: false, plugins: {legend: {display: false}},
                    scales: {x: {beginAtZero: true, ticks: {precision: 0}}}}
            });
        </script>
    </body>
</html>
