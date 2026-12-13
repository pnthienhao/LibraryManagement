<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Book details · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <form class="card" action="MainController" method="post">
                <h2 style="margin-top:0">${empty requestScope.BOOK.id or requestScope.BOOK.id == 0 ? 'Add a book' : 'Edit book'}</h2>
                <input type="hidden" name="id" value="${requestScope.BOOK.id}">
                <%@include file="filterfields.jsp" %>

                <div class="form-group ${not empty requestScope.ERROR.titleError ? 'has-error' : ''}">
                    <label for="title" class="control-label">Title</label>
                    <input id="title" type="text" name="title" class="form-control" maxlength="100"
                           value="<c:out value='${requestScope.BOOK.title}'/>" autofocus>
                    <span class="help-block"><c:out value="${requestScope.ERROR.titleError}"/></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.authorError ? 'has-error' : ''}">
                    <label for="authorId" class="control-label">Author</label>
                    <select id="authorId" name="authorId" class="form-control">
                        <c:forEach var="a" items="${requestScope.AUTHORS}">
                            <option value="${a.id}" ${a.id == requestScope.BOOK.authorId ? 'selected' : ''}><c:out value="${a.name}"/></option>
                        </c:forEach>
                    </select>
                    <span class="help-block"><c:out value="${requestScope.ERROR.authorError}"/>
                        <a href="MainController?action=Lookup&type=author">Manage authors</a></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.categoryError ? 'has-error' : ''}">
                    <label for="categoryId" class="control-label">Category</label>
                    <select id="categoryId" name="categoryId" class="form-control">
                        <c:forEach var="cg" items="${requestScope.CATEGORIES}">
                            <option value="${cg.id}" ${cg.id == requestScope.BOOK.categoryId ? 'selected' : ''}><c:out value="${cg.name}"/></option>
                        </c:forEach>
                    </select>
                    <span class="help-block"><c:out value="${requestScope.ERROR.categoryError}"/>
                        <a href="MainController?action=Lookup&type=category">Manage categories</a></span>
                </div>
                <div class="row">
                    <div class="col-sm-4 form-group ${not empty requestScope.ERROR.quantityError ? 'has-error' : ''}">
                        <label for="quantity" class="control-label">Copies to lend</label>
                        <input id="quantity" type="number" name="quantity" class="form-control" min="0" max="999"
                               value="${empty requestScope.BOOK ? 1 : requestScope.BOOK.quantity}">
                        <span class="help-block"><c:out value="${requestScope.ERROR.quantityError}"/></span>
                    </div>
                    <div class="col-sm-4 form-group ${not empty requestScope.ERROR.stockError ? 'has-error' : ''}">
                        <label for="stock" class="control-label">Copies to sell</label>
                        <input id="stock" type="number" name="stock" class="form-control" min="0" max="999"
                               value="${empty requestScope.BOOK ? 0 : requestScope.BOOK.stock}">
                        <span class="help-block"><c:out value="${requestScope.ERROR.stockError}"/></span>
                    </div>
                    <div class="col-sm-4 form-group ${not empty requestScope.ERROR.priceError ? 'has-error' : ''}">
                        <label for="price" class="control-label">Price (₫)</label>
                        <input id="price" type="number" name="price" class="form-control" min="0" step="1000"
                               value="${empty requestScope.BOOK ? 0 : requestScope.BOOK.price}">
                        <span class="help-block"><c:out value="${requestScope.ERROR.priceError}"/></span>
                    </div>
                </div>
                <button type="submit" name="action" value="Save" class="btn btn-brass">Save book</button>
                <a class="btn btn-default"
                   href="MainController?action=Search&${requestScope.FILTER.query}&page=${requestScope.FILTER.page}">Cancel</a>
            </form>
        </div>
    </body>
</html>
