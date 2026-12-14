<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Orders · FPT University Library</title>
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
                                <strong>Order #${o.id}<c:if test="${sessionScope.USER.admin}"> by <c:out value="${o.userID}"/></c:if></strong>
                                    <span class="meta">
                                        <span class="sub"><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></span>
                                    <span class="status st-${o.status}">${o.status}</span>
                                    <strong><fmt:formatNumber value="${o.total}" pattern="#,##0"/> ₫</strong>
                                </span>
                            </header>
                            <table class="table">
                                <c:forEach var="i" items="${o.items}">
                                    <tr>
                                        <td><c:out value="${i.title}"/> <span class="sub">by <c:out value="${i.author}"/></span></td>
                                        <td>${i.quantity} × <fmt:formatNumber value="${i.price}" pattern="#,##0"/> ₫</td>
                                        <td class="text-right"><fmt:formatNumber value="${i.subtotal}" pattern="#,##0"/> ₫</td>
                                    </tr>
                                </c:forEach>
                            </table>
                            <div class="foot">
                                <span>
                                    <c:choose>
                                        <c:when test="${o.deliveryMethod == 'DELIVERY'}">Delivery to: <c:out value="${o.address}"/></c:when>
                                        <c:otherwise>Pick up at the library desk</c:otherwise>
                                    </c:choose>
                                </span>
                                <form class="inline-form" action="MainController" method="post">
                                    <input type="hidden" name="id" value="${o.id}">
                                    <input type="hidden" name="action" value="OrderStatus">
                                    <c:if test="${sessionScope.USER.admin and o.status == 'PENDING'}">
                                        <button type="submit" name="to" value="CONFIRMED" class="btn btn-brass btn-sm">Confirm</button>
                                    </c:if>
                                    <c:if test="${sessionScope.USER.admin and o.status == 'CONFIRMED'}">
                                        <button type="submit" name="to" value="COMPLETED" class="btn btn-brass btn-sm">Mark completed</button>
                                    </c:if>
                                    <c:if test="${(sessionScope.USER.admin and (o.status == 'PENDING' or o.status == 'CONFIRMED')) or (not sessionScope.USER.admin and o.status == 'PENDING')}">
                                        <button type="submit" name="to" value="CANCELLED" class="btn btn-default btn-sm"
                                                onclick="return confirm('Cancel this order? The books go back in stock.')">Cancel order</button>
                                    </c:if>
                                </form>
                            </div>
                        </section>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
