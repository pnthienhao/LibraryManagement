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
Catalog</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700;800&family=Noto+Serif:wght@700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <section class="hero">
            <div class="container">
                <div class="hero-copy">
                    <h1>Borrow it for two weeks, or keep it for good.</h1>
                    <p class="lead">Search the FPT University collection by title or author.</p>
                    <form class="hero-search" action="MainController" method="get">
                        <input type="hidden" name="action" value="Search">
                        <input type="hidden" name="cat" value="${requestScope.CAT}">
                        <input type="text" name="kw" class="form-control input-lg" placeholder="Search by title or author"
                               value="<c:out value='${requestScope.KW}'/>">
                        <button type="submit" class="btn btn-spruce btn-lg">Search</button>
                    </form>
                    <div class="chips">
                        <c:url var="allUrl" value="MainController">
                            <c:param name="action" value="Search"/><c:param name="kw" value="${requestScope.KW}"/>
                        </c:url>
                        <a class="chip ${empty requestScope.CAT ? 'on' : ''}" href="${allUrl}">All</a>
                        <c:forEach var="cat" items="${requestScope.CATEGORIES}">
                            <c:url var="catUrl" value="MainController">
                                <c:param name="action" value="Search"/><c:param name="kw" value="${requestScope.KW}"/>
                                <c:param name="cat" value="${cat}"/>
                            </c:url>
                            <a class="chip ${cat == requestScope.CAT ? 'on' : ''}" href="${catUrl}">${cat}</a>
                        </c:forEach>
                    </div>
                </div>
                <div class="shelf" aria-hidden="true">
                    <i></i><i></i><i></i><i></i><i class="lean"></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i>
                </div>
            </div>
        </section>

        <div class="container">
            <div class="page-head">
                <h2>${empty requestScope.CAT ? 'All books' : requestScope.CAT} <small>${requestScope.TOTAL} found</small></h2>
                <c:if test="${sessionScope.USER.admin}">
                    <a class="btn btn-brass" href="MainController?action=NewBook">Add a book</a>
                </c:if>
            </div>

            <c:choose>
                <c:when test="${empty requestScope.LIST}">
                    <div class="empty">No books match your search. Try a shorter keyword or another category.</div>
                </c:when>
                <c:otherwise>
                    <div class="book-grid">
                        <c:forEach var="b" items="${requestScope.LIST}">
                            <article class="book">
                                <div class="cover c${b.id % 5}">
                                    <span class="cat"><c:out value="${b.category}"/></span>
                                    <div class="ctitle"><c:out value="${b.title}"/></div>
                                    <div class="cauthor"><c:out value="${b.author}"/></div>
                                </div>
                                <div class="book-body">
                                    <c:choose>
                                        <c:when test="${b.stock > 0}">
                                            <div class="price"><fmt:formatNumber value="${b.price}" pattern="#,##0"/> ₫</div>
                                        </c:when>
                                        <c:otherwise><div class="price na">Not for sale right now</div></c:otherwise>
                                    </c:choose>
                                    <div class="avail ${b.quantity == 0 ? 'out' : ''}"><c:choose><c:when test="${b.quantity == 0}">No copies to borrow</c:when><c:otherwise>${b.quantity} to borrow</c:otherwise></c:choose></div>
                                    <div class="avail ${b.stock == 0 ? 'out' : ''}"><c:choose><c:when test="${b.stock == 0}">Sold out</c:when><c:otherwise>${b.stock} in stock</c:otherwise></c:choose></div>
                                    <form class="book-actions" action="MainController" method="post">
                                        <input type="hidden" name="id" value="${b.id}">
                                        <input type="hidden" name="kw" value="<c:out value='${requestScope.KW}'/>">
                                        <input type="hidden" name="cat" value="${requestScope.CAT}">
                                        <input type="hidden" name="page" value="${requestScope.PAGE}">
                                        <c:if test="${not sessionScope.USER.admin}">
                                            <c:if test="${b.stock > 0}">
                                                <button type="submit" name="action" value="AddToCart" class="btn btn-brass btn-sm">Add to cart</button>
                                            </c:if>
                                            <c:if test="${b.quantity > 0}">
                                                <button type="submit" name="action" value="Borrow" class="btn btn-line btn-sm">Borrow</button>
                                            </c:if>
                                        </c:if>
                                        <c:if test="${sessionScope.USER.admin}">
                                            <c:url var="editUrl" value="MainController">
                                                <c:param name="action" value="Edit"/><c:param name="id" value="${b.id}"/>
                                                <c:param name="kw" value="${requestScope.KW}"/><c:param name="cat" value="${requestScope.CAT}"/>
                                                <c:param name="page" value="${requestScope.PAGE}"/>
                                            </c:url>
                                            <a class="btn btn-line btn-sm" href="${editUrl}">Edit</a>
                                            <button type="submit" name="action" value="Delete" class="btn btn-danger btn-sm"
                                                    onclick="return confirm('Remove this book from the catalog?')">Remove</button>
                                        </c:if>
                                    </form>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                    <c:if test="${requestScope.PAGES > 1}">
                        <ul class="pagination">
                            <c:forEach var="p" begin="1" end="${requestScope.PAGES}">
                                <c:url var="pageUrl" value="MainController">
                                    <c:param name="action" value="Search"/><c:param name="kw" value="${requestScope.KW}"/>
                                    <c:param name="cat" value="${requestScope.CAT}"/><c:param name="page" value="${p}"/>
                                </c:url>
                                <li class="${p == requestScope.PAGE ? 'active' : ''}"><a href="${pageUrl}">${p}</a></li>
                            </c:forEach>
                        </ul>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
