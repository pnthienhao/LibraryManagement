<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Sign in · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body class="landing">
        <header class="landing-top container">
            <div class="badge-fpt">
                <img src="images/Logo_FPT_Education.png" alt="Trường Đại học FPT">
            </div>
        </header>

        <main class="landing-main container">
            <h1>Read widely. Borrow freely.<br><em>Keep what you love.</em></h1>
            <p class="lead">The campus library and bookstore in one place. Find a book on the shelf, take it home for two weeks, or order your own copy.</p>
            <ul class="perk-row">
                <li><span class="glyphicon glyphicon-search"></span>Search the whole catalog</li>
                <li><span class="glyphicon glyphicon-book"></span>Borrow up to 3 books for 14 days</li>
                <li><span class="glyphicon glyphicon-shopping-cart"></span>Buy your own copy</li>
            </ul>

            <form class="signin-card" action="MainController" method="post">
                <div class="stripe"></div>
                <div class="body">
                    <h2>Sign in</h2>
                    <p class="sub">Use your library account to borrow and buy.</p>
                    <c:if test="${not empty requestScope.MSG}">
                        <div class="alert alert-success"><c:out value="${requestScope.MSG}"/></div>
                    </c:if>
                    <c:if test="${not empty requestScope.ERROR.loginError}">
                        <div class="alert alert-danger"><c:out value="${requestScope.ERROR.loginError}"/></div>
                    </c:if>
                    <div class="form-group ${not empty requestScope.ERROR.userIDError ? 'has-error' : ''}">
                        <label for="userID" class="control-label">Username</label>
                        <input id="userID" type="text" name="userID" class="form-control" maxlength="20"
                               value="<c:out value='${requestScope.userID}'/>" autofocus>
                        <span class="help-block"><c:out value="${requestScope.ERROR.userIDError}"/></span>
                    </div>
                    <div class="form-group ${not empty requestScope.ERROR.passwordError ? 'has-error' : ''}">
                        <label for="password" class="control-label">Password</label>
                        <input id="password" type="password" name="password" class="form-control">
                        <span class="help-block"><c:out value="${requestScope.ERROR.passwordError}"/></span>
                    </div>
                    <button type="submit" name="action" value="Login" class="btn btn-brass btn-block btn-lg">Sign in</button>
                    <p class="login-link">New here? <a href="register.jsp"><strong>Create an account</strong></a></p>
                    <div class="demo">
                        Demo accounts<br>
                        <b>admin</b> / admin123 (librarian)<br>
                        <b>member</b> / member123 (student)
                    </div>
                </div>
            </form>
        </main>

        <div class="landing-shelf" aria-hidden="true">
            <div class="shelf">
                <c:forEach begin="1" end="46" var="n"><i class="${n == 9 ? 'lean' : ''}"></i></c:forEach>
            </div>
        </div>
    </body>
</html>
