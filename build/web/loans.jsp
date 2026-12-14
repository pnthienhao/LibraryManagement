<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Loans · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>${sessionScope.USER.admin ? 'All loans' : 'My loans'}</h2></div>
                    <c:if test="${not sessionScope.USER.admin and (requestScope.FINES_DUE > 0 or requestScope.OVERDUE_COUNT > 0)}">
                <div class="alert alert-warning">
                    <strong>You cannot borrow or renew right now.</strong>
                    <c:if test="${requestScope.OVERDUE_COUNT > 0}">${requestScope.OVERDUE_COUNT} book(s) are overdue: return them.</c:if>
                    <c:if test="${requestScope.FINES_DUE > 0}">You owe <fmt:formatNumber value="${requestScope.FINES_DUE}" pattern="#,##0"/> ₫ in late fees: pay it in the list below.</c:if>
                    </div>
            </c:if>
            <div class="note" style="margin-top:0">Loans last 14 days. You can renew once for 7 more days (not after the due date).
                A late return costs 2,000 ₫ per day, and the fee must be paid before you can borrow again.</div>
                <c:choose>
                    <c:when test="${empty requestScope.LIST}">
                    <div class="empty">
                        No loans yet. <a href="MainController?action=Search">Browse the catalog</a> to borrow your first book.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-lib">
                            <thead>
                                <tr>
                                    <th>Book</th>
                                    <c:if test="${sessionScope.USER.admin}"><th>Member</th></c:if>
                                        <th>Borrowed</th><th>Due</th><th>Late fee</th><th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="l" items="${requestScope.LIST}">
                                    <tr class="${l.overdue ? 'overdue' : ''}">
                                        <td class="spine"><strong><c:out value="${l.bookTitle}"/></strong></td>
                                        <c:if test="${sessionScope.USER.admin}"><td><c:out value="${l.userID}"/></td></c:if>
                                        <td>${l.borrowDate}</td>
                                        <td>${l.dueDate}<c:if test="${l.renewCount > 0}"> <span class="sub">(renewed)</span></c:if></td>
                                            <td>
                                            <c:choose>
                                                <c:when test="${l.fineAmount > 0}">
                                                    <strong style="color:var(--red)"><fmt:formatNumber value="${l.fineAmount}" pattern="#,##0"/> ₫</strong>
                                                    <c:choose>
                                                        <c:when test="${l.fineDue}">
                                                            <div>
                                                                <span class="label label-danger">Unpaid</span>
                                                                <form class="inline-form" action="MainController" method="post">
                                                                    <input type="hidden" name="action" value="PayFine">
                                                                    <input type="hidden" name="id" value="${l.id}">
                                                                    <button type="submit" class="btn btn-brass btn-xs"
                                                                            onclick="return confirm('${sessionScope.USER.admin ? 'Mark this fee as collected at the desk?' : 'Pay this late fee now? This is a demo, the payment always succeeds.'}')">${sessionScope.USER.admin ? 'Mark as paid' : 'Pay fee'}</button>
                                                                </form>
                                                            </div>
                                                        </c:when>
                                                        <c:when test="${l.finePaid}">
                                                            <div><span class="label label-success">Paid ${l.finePaidDate}</span></div>
                                                        </c:when>
                                                        <c:otherwise><div class="sub">still growing</div></c:otherwise>
                                                    </c:choose>
                                                </c:when>
                                                <c:otherwise><span class="sub">None</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty l.returnDate}">
                                                    <span class="label label-success">Returned ${l.returnDate}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:if test="${l.overdue}"><span class="label label-danger">${l.overdueDays} days late</span></c:if>
                                                        <form class="inline-form" action="MainController" method="post">
                                                            <input type="hidden" name="id" value="${l.id}">
                                                        <button type="submit" name="action" value="Return" class="btn btn-spruce btn-xs">Return</button>
                                                        <c:if test="${not sessionScope.USER.admin and l.canRenew}">
                                                            <button type="submit" name="action" value="Renew" class="btn btn-line btn-xs">Renew +7 days</button>
                                                        </c:if>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
