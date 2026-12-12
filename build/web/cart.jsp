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
Your cart</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>Your cart</h2></div>
            <c:choose>
                <c:when test="${empty sessionScope.CART or sessionScope.CART.count == 0}">
                    <div class="empty">
                        Your cart is empty. <a href="MainController?action=Search">Browse the catalog</a> to add a book.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-lib">
                            <thead><tr><th>Book</th><th>Price</th><th>Quantity</th><th>Subtotal</th></tr></thead>
                            <tbody>
                                <c:forEach var="i" items="${sessionScope.CART.items}">
                                    <tr>
                                        <td class="spine">
                                            <strong><c:out value="${i.title}"/></strong>
                                            <div class="sub"><c:out value="${i.author}"/></div>
                                        </td>
                                        <td><fmt:formatNumber value="${i.price}" pattern="#,##0"/> ₫</td>
                                        <td>
                                            <form class="qty-form" action="MainController" method="post">
                                                <input type="hidden" name="action" value="UpdateCart">
                                                <input type="hidden" name="id" value="${i.bookId}">
                                                <input type="number" name="quantity" min="1" max="999" value="${i.quantity}" class="form-control input-sm">
                                                <button type="submit" class="btn btn-line btn-sm">Update</button>
                                                <button type="submit" name="remove" value="1" class="btn btn-default btn-sm">Remove</button>
                                            </form>
                                        </td>
                                        <td><strong><fmt:formatNumber value="${i.subtotal}" pattern="#,##0"/> ₫</strong></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="summary">
                        <div>Total (${sessionScope.CART.count} items)<div class="total"><fmt:formatNumber value="${sessionScope.CART.total}" pattern="#,##0"/> ₫</div></div>
                        <div>
                            <a class="btn btn-default" href="MainController?action=Search">Keep shopping</a>
                            <a class="btn btn-brass btn-lg" href="MainController?action=Checkout">Checkout</a>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
