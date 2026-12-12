<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>
Loans</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600&family=Literata:wght@700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>${sessionScope.USER.admin ? 'All loans' : 'My loans'}</h2></div>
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
                                    <th>Borrowed</th><th>Due</th><th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="l" items="${requestScope.LIST}">
                                    <tr class="${l.overdue ? 'overdue' : ''}">
                                        <td class="spine"><strong><c:out value="${l.bookTitle}"/></strong></td>
                                        <c:if test="${sessionScope.USER.admin}"><td><c:out value="${l.userID}"/></td></c:if>
                                        <td>${l.borrowDate}</td>
                                        <td>${l.dueDate}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty l.returnDate}">
                                                    <span class="label label-success">Returned ${l.returnDate}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:if test="${l.overdue}"><span class="label label-danger">Overdue</span></c:if>
                                                    <form class="inline-form" action="MainController" method="post">
                                                        <input type="hidden" name="action" value="Return">
                                                        <input type="hidden" name="id" value="${l.id}">
                                                        <button type="submit" class="btn btn-spruce btn-xs">Return</button>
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
        <script src="scripts/jquery.min.js"></script>
        <script src="scripts/bootstrap.min.js"></script>
    </body>
</html>
