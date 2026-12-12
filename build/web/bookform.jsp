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
Book details</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <form class="card" action="MainController" method="post">
                <h2 style="margin-top:0">${empty requestScope.BOOK.id or requestScope.BOOK.id == 0 ? 'Add a book' : 'Edit book'}</h2>
                <input type="hidden" name="id" value="${requestScope.BOOK.id}">
                <input type="hidden" name="kw" value="<c:out value='${requestScope.KW}'/>">
                <input type="hidden" name="cat" value="${requestScope.CAT}">
                <input type="hidden" name="page" value="${requestScope.PAGE}">

                <div class="form-group ${not empty requestScope.ERROR.titleError ? 'has-error' : ''}">
                    <label for="title" class="control-label">Title</label>
                    <input id="title" type="text" name="title" class="form-control" maxlength="100"
                           value="<c:out value='${requestScope.BOOK.title}'/>" autofocus>
                    <span class="help-block"><c:out value="${requestScope.ERROR.titleError}"/></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.authorError ? 'has-error' : ''}">
                    <label for="author" class="control-label">Author</label>
                    <input id="author" type="text" name="author" class="form-control" maxlength="50"
                           value="<c:out value='${requestScope.BOOK.author}'/>">
                    <span class="help-block"><c:out value="${requestScope.ERROR.authorError}"/></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.categoryError ? 'has-error' : ''}">
                    <label for="category" class="control-label">Category</label>
                    <select id="category" name="category" class="form-control">
                        <c:forEach var="cat" items="${requestScope.CATEGORIES}">
                            <option value="${cat}" ${cat == requestScope.BOOK.category ? 'selected' : ''}>${cat}</option>
                        </c:forEach>
                    </select>
                    <span class="help-block"><c:out value="${requestScope.ERROR.categoryError}"/></span>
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
                <c:url var="backUrl" value="MainController">
                    <c:param name="action" value="Search"/><c:param name="kw" value="${requestScope.KW}"/>
                    <c:param name="cat" value="${requestScope.CAT}"/><c:param name="page" value="${requestScope.PAGE}"/>
                </c:url>
                <a class="btn btn-default" href="${backUrl}">Cancel</a>
            </form>
        </div>
    </body>
</html>
