<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Checkout · FPT University Library</title>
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

            <form action="MainController" method="post">
                <div class="panel" style="margin-top:18px">
                    <h3>How do you want to get your books?</h3>
                    <label class="delivery-opt">
                        <input type="radio" name="delivery" value="PICKUP" ${requestScope.DELIVERY != 'DELIVERY' ? 'checked' : ''}>
                        <span>Pick up at the library desk (free)</span>
                    </label>
                    <label class="delivery-opt">
                        <input type="radio" name="delivery" value="DELIVERY" ${requestScope.DELIVERY == 'DELIVERY' ? 'checked' : ''}>
                        <span>Home delivery (free in this demo)</span>
                    </label>
                    <div class="form-group ${not empty requestScope.ERROR.addressError ? 'has-error' : ''}" style="margin-bottom:0">
                        <label for="address" class="control-label">Delivery address (only needed for home delivery)</label>
                        <textarea id="address" name="address" rows="2" maxlength="200" class="form-control"><c:out value="${requestScope.ADDRESS}"/></textarea>
                        <span class="help-block"><c:out value="${requestScope.ERROR.addressError}"/></span>
                    </div>
                </div>
                <div class="note">This is a demo store: no real payment is taken. “Pay now” always succeeds, “Cancel” keeps everything in your cart.</div>
                <div class="summary" style="margin-top:0">
                    <div>Amount to pay<div class="total"><fmt:formatNumber value="${sessionScope.CART.total}" pattern="#,##0"/> ₫</div></div>
                    <div>
                        <a class="btn btn-default btn-lg" href="MainController?action=Cart&cancelled=1">Cancel</a>
                        <button type="submit" name="action" value="Pay" class="btn btn-brass btn-lg">Pay now</button>
                    </div>
                </div>
            </form>
        </div>
    </body>
</html>
