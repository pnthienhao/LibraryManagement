<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- Header + flash messages, included by every page after login. Messages come from request attributes. --%>
<header class="topbar">
    <div class="container topbar-in">
        <a class="wordmark" href="MainController?action=Search">
            <img class="brand-logo" src="images/Logo_FPT_Education.png" alt="Trường Đại học FPT">
        </a>
        <nav class="menu">
            <a href="MainController?action=Search">Catalog</a>
            <a href="MainController?action=Loans">${sessionScope.USER.admin ? 'All loans' : 'My loans'}</a>
            <a href="MainController?action=Orders">${sessionScope.USER.admin ? 'All orders' : 'My orders'}</a>
            <c:if test="${sessionScope.USER.admin}">
                <a href="MainController?action=Dashboard">Dashboard</a>
                <a href="MainController?action=Users">Users</a>
                <a href="MainController?action=Lookup&type=category">Categories</a>
                <a href="MainController?action=Lookup&type=author">Authors</a>
            </c:if>
        </nav>
        <div class="tools">
            <c:if test="${not sessionScope.USER.admin}">
                <a class="cart-link" href="MainController?action=Cart">
                    <span class="glyphicon glyphicon-shopping-cart"></span> Cart
                    <span class="badge">${empty sessionScope.CART ? 0 : sessionScope.CART.count}</span>
                </a>
            </c:if>
            <a class="who" href="MainController?action=Profile" title="My profile">
                <span class="glyphicon glyphicon-user"></span> <c:out value="${sessionScope.USER.fullName}"/></a>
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
