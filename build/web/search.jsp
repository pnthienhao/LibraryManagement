<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Catalog · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <%-- hour of the day (0-23, server time) for the greeting --%>
        <jsp:useBean id="now" class="java.util.Date"/>
        <fmt:formatDate var="hour" value="${now}" pattern="H"/>
        <section class="home-top">
            <div class="container">
                <p class="hello">${hour < 12 ? 'Good morning' : (hour < 18 ? 'Good afternoon' : 'Good evening')}, <c:out value="${sessionScope.USER.fullName}"/></p>
                <h1>What would you like to read today?</h1>
                <form id="sf" class="search-pill" action="MainController" method="get">
                    <input type="hidden" name="action" value="Search">
                    <input type="hidden" name="cat" value="${requestScope.FILTER.cat}">
                    <span class="glyphicon glyphicon-search" style="color:var(--mute)"></span>
                    <input type="text" name="kw" placeholder="Search by title or author" aria-label="Search by title or author"
                           value="<c:out value='${requestScope.FILTER.kw}'/>">
                    <button type="submit" class="btn btn-brass btn-lg">Search</button>
                </form>
            </div>
        </section>

        <div class="container">
            <div class="tiles">
                <a class="tile all ${requestScope.FILTER.cat == 0 ? 'on' : ''}"
                   href="MainController?action=Search&${requestScope.FILTER.queryForCat(0)}"><b>All books</b><span>Browse everything</span></a>
                <c:forEach var="cat" items="${requestScope.CATEGORIES}" varStatus="st">
                    <a class="tile c${(st.index + 2) % 5} ${cat.id == requestScope.FILTER.cat ? 'on' : ''}"
                       href="MainController?action=Search&${requestScope.FILTER.queryForCat(cat.id)}"><b><c:out value="${cat.name}"/></b><span>${cat.used} books</span></a>
                        </c:forEach>
            </div>
            <div class="filterbar">
                <div>
                    <label for="sort">Sort by</label>
                    <select id="sort" name="sort" form="sf" class="form-control">
                        <option value="newest" ${requestScope.FILTER.sort == 'newest' ? 'selected' : ''}>Newest</option>
                        <option value="priceAsc" ${requestScope.FILTER.sort == 'priceAsc' ? 'selected' : ''}>Price: low to high</option>
                        <option value="priceDesc" ${requestScope.FILTER.sort == 'priceDesc' ? 'selected' : ''}>Price: high to low</option>
                        <option value="titleAsc" ${requestScope.FILTER.sort == 'titleAsc' ? 'selected' : ''}>Title: A to Z</option>
                        <option value="titleDesc" ${requestScope.FILTER.sort == 'titleDesc' ? 'selected' : ''}>Title: Z to A</option>
                    </select>
                </div>
                <div class="${not empty requestScope.FILTER.priceError ? 'has-error' : ''}">
                    <label for="minPrice">Price from (₫)</label>
                    <input id="minPrice" type="number" name="minPrice" form="sf" min="0" max="10000000" step="1000" class="form-control price-in"
                           value="${requestScope.FILTER.minPrice < 0 ? '' : requestScope.FILTER.minPrice}">
                </div>
                <div class="${not empty requestScope.FILTER.priceError ? 'has-error' : ''}">
                    <label for="maxPrice">to (₫)</label>
                    <input id="maxPrice" type="number" name="maxPrice" form="sf" min="0" max="10000000" step="1000" class="form-control price-in"
                           value="${requestScope.FILTER.maxPrice < 0 ? '' : requestScope.FILTER.maxPrice}">
                </div>
                <div>
                    <label for="avail">Availability</label>
                    <select id="avail" name="avail" form="sf" class="form-control">
                        <option value="" ${empty requestScope.FILTER.avail ? 'selected' : ''}>Any</option>
                        <option value="borrow" ${requestScope.FILTER.avail == 'borrow' ? 'selected' : ''}>Can borrow now</option>
                        <option value="buy" ${requestScope.FILTER.avail == 'buy' ? 'selected' : ''}>In stock to buy</option>
                    </select>
                </div>
                <button type="submit" form="sf" class="btn btn-brass">Apply</button>
                <a class="btn btn-default" href="MainController?action=Search">Reset</a>
                <c:if test="${not empty requestScope.FILTER.priceError}">
                    <div class="price-error"><c:out value="${requestScope.FILTER.priceError}"/></div>
                </c:if>
            </div>

            <div class="page-head">
                <h2>Books <small>${requestScope.TOTAL} found</small></h2>
                <c:if test="${sessionScope.USER.admin}">
                    <a class="btn btn-brass" href="MainController?action=NewBook">Add a book</a>
                </c:if>
            </div>

            <c:choose>
                <c:when test="${empty requestScope.LIST}">
                    <div class="empty">${empty requestScope.FILTER.priceError ? 'No books match your search. Try a shorter keyword or clear some filters.' : 'Fix the price range above to see results.'}</div>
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
                                        <%@include file="filterfields.jsp" %>
                                        <c:if test="${not sessionScope.USER.admin}">
                                            <c:if test="${b.stock > 0}">
                                                <button type="submit" name="action" value="AddToCart" class="btn btn-brass btn-sm">Add to cart</button>
                                            </c:if>
                                            <c:if test="${b.quantity > 0}">
                                                <button type="submit" name="action" value="Borrow" class="btn btn-line btn-sm">Borrow</button>
                                            </c:if>
                                        </c:if>
                                        <c:if test="${sessionScope.USER.admin}">
                                            <a class="btn btn-line btn-sm"
                                               href="MainController?action=Edit&id=${b.id}&${requestScope.FILTER.query}&page=${requestScope.FILTER.page}">Edit</a>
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
                                <li class="${p == requestScope.FILTER.page ? 'active' : ''}">
                                    <a href="MainController?action=Search&${requestScope.FILTER.query}&page=${p}">${p}</a>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </body>
</html>
