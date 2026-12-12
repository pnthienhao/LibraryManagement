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
Checkout</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>Review and pay</h2></div>
            <div class="table-responsive">
                <table class="table table-lib">
                    <thead><tr><th>Book</th><th>Price</th><th>Qty</th><th>Subtotal</th></tr></thead>
                    <tbody>
                        <c:forEach var="i" items="${sessionScope.CART.items}">
                            <tr>
                                <td class="spine"><strong><c:out value="${i.title}"/></strong></td>
                                <td><fmt:formatNumber value="${i.price}" pattern="#,##0"/> ₫</td>
                                <td>${i.quantity}</td>
                                <td><fmt:formatNumber value="${i.subtotal}" pattern="#,##0"/> ₫</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="note">This is a demo store: no real payment is taken. “Pay now” always succeeds, “Cancel” keeps everything in your cart.</div>
            <div class="summary">
                <div>Amount to pay<div class="total"><fmt:formatNumber value="${sessionScope.CART.total}" pattern="#,##0"/> ₫</div></div>
                <form action="MainController" method="post" style="display:flex;gap:8px;align-items:center">
                    <a class="btn btn-default btn-lg" href="MainController?action=Cart&cancelled=1">Cancel</a>
                    <button type="submit" name="action" value="Pay" class="btn btn-brass btn-lg">Pay now</button>
                </form>
            </div>
        </div>
    </body>
</html>
