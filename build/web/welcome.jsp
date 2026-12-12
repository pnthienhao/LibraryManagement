<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- Header + flash messages, included by every page after login. Messages come from request attributes. --%>
<header class="topbar">
    <div class="container topbar-in">
        <a class="wordmark" href="MainController?action=Search">
            <span class="fpt"><span class="f">F</span><span class="p">P</span><span class="t">T</span></span>
            <span class="name">University Library<small>Books to borrow and to keep</small></span>
        </a>
        <nav class="menu">
            <a href="MainController?action=Search">Catalog</a>
            <a href="MainController?action=Loans">${sessionScope.USER.admin ? 'All loans' : 'My loans'}</a>
            <a href="MainController?action=Orders">${sessionScope.USER.admin ? 'All orders' : 'My orders'}</a>
        </nav>
        <div class="tools">
            <c:if test="${not sessionScope.USER.admin}">
                <a class="cart-link" href="MainController?action=Cart">
                    <span class="glyphicon glyphicon-shopping-cart"></span> Cart
                    <span class="badge">${empty sessionScope.CART ? 0 : sessionScope.CART.count}</span>
                </a>
            </c:if>
            <span class="who"><c:out value="${sessionScope.USER.fullName}"/></span>
            <a class="btn btn-line btn-sm" href="MainController?action=Logout">Log out</a>
        </div>
    </div>
</header>
<c:if test="${not empty requestScope.MSG or not empty requestScope.ERROR.message}">
    <div class="container flash">
        <c:if test="${not empty requestScope.MSG}">
            <div class="alert alert-success"><c:out value="${requestScope.MSG}"/></div>
        </c:if>
        <c:if test="${not empty requestScope.ERROR.message}">
            <div class="alert alert-danger"><c:out value="${requestScope.ERROR.message}"/></div>
        </c:if>
    </div>
</c:if>
