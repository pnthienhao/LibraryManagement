<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Sign in · FPT University Library</title>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;600;700;800&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <div class="login">
            <section class="intro">
                <div class="badge-fpt">
                    <span class="fpt"><span class="f">F</span><span class="p">P</span><span class="t">T</span></span>
                    <span>University Library</span>
                </div>
                <h1>Read widely. Borrow freely. Keep what you love.</h1>
                <p class="lead">The campus library and bookstore in one place. Find a book on the shelf, take it home for two weeks, or order your own copy.</p>
                <ul class="perks">
                    <li>
                        <span class="ico glyphicon glyphicon-search"></span>
                        <div><strong>Search the catalog</strong><span class="d">Look up books by title or author and filter by subject.</span></div>
                    </li>
                    <li>
                        <span class="ico glyphicon glyphicon-book"></span>
                        <div><strong>Borrow up to 3 books</strong><span class="d">Every loan lasts 14 days. Return it online when you are done.</span></div>
                    </li>
                    <li>
                        <span class="ico glyphicon glyphicon-shopping-cart"></span>
                        <div><strong>Buy your own copy</strong><span class="d">Add books to your cart, check out, and follow your orders.</span></div>
                    </li>
                </ul>
                <div class="shelf" aria-hidden="true">
                    <i></i><i></i><i></i><i></i><i></i><i></i><i class="lean"></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i>
                </div>
            </section>

            <section class="signin">
                <form class="card" action="MainController" method="post">
                    <h2 style="margin-top:0">Sign in</h2>
                    <p class="sub" style="color:var(--mute)">Use your library account to borrow and buy.</p>
                    <c:if test="${not empty requestScope.ERROR.loginError}">
                        <div class="alert alert-danger"><c:out value="${requestScope.ERROR.loginError}"/></div>
                    </c:if>
                    <div class="form-group ${not empty requestScope.ERROR.userIDError ? 'has-error' : ''}">
                        <label for="userID" class="control-label">Username</label>
                        <input id="userID" type="text" name="userID" class="form-control input-lg" maxlength="20"
                               value="<c:out value='${requestScope.userID}'/>" autofocus>
                        <span class="help-block"><c:out value="${requestScope.ERROR.userIDError}"/></span>
                    </div>
                    <div class="form-group ${not empty requestScope.ERROR.passwordError ? 'has-error' : ''}">
                        <label for="password" class="control-label">Password</label>
                        <input id="password" type="password" name="password" class="form-control input-lg">
                        <span class="help-block"><c:out value="${requestScope.ERROR.passwordError}"/></span>
                    </div>
                    <button type="submit" name="action" value="Login" class="btn btn-brass btn-block btn-lg">Sign in</button>
                    <div class="demo">
                        Demo accounts<br>
                        <b>admin</b> / admin123 (librarian)<br>
                        <b>member</b> / member123 (student)
                    </div>
                </form>
            </section>
        </div>
    </body>
</html>
