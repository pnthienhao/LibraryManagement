<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>
Orders</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>${sessionScope.USER.admin ? 'All orders' : 'My orders'}</h2></div>
            <c:choose>
                <c:when test="${empty requestScope.LIST}">
                    <div class="empty">No orders yet. <a href="MainController?action=Search">Find a book you like.</a></div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="o" items="${requestScope.LIST}">
                        <section class="panel-order">
                            <header>
                                <strong>Order #${o.id}
                                    <c:if test="${sessionScope.USER.admin}"> · <c:out value="${o.userID}"/></c:if></strong>
                                <span class="sub"><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></span>
                                <strong><fmt:formatNumber value="${o.total}" pattern="#,##0"/> ₫</strong>
                            </header>
                            <table class="table">
                                <c:forEach var="i" items="${o.items}">
                                    <tr>
                                        <td><c:out value="${i.title}"/> <span class="sub">— <c:out value="${i.author}"/></span></td>
                                        <td>${i.quantity} × <fmt:formatNumber value="${i.price}" pattern="#,##0"/> ₫</td>
                                        <td class="text-right"><fmt:formatNumber value="${i.subtotal}" pattern="#,##0"/> ₫</td>
                                    </tr>
                                </c:forEach>
                            </table>
                        </section>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
