<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Create account · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body class="auth-page">
        <div class="auth-wrap">
            <a class="wordmark" href="login.jsp">
                <img class="brand-logo" src="images/Logo_FPT_Education.png" alt="Trường Đại học FPT">
            </a>
            <form class="card" action="MainController" method="post">
                <h2 style="margin-top:0">Create your account</h2>
                <p style="color:var(--mute)">It takes a minute. You can borrow and buy books right after.</p>
                <div class="form-group ${not empty requestScope.ERROR.userIDError ? 'has-error' : ''}">
                    <label for="userID" class="control-label">Username</label>
                    <input id="userID" type="text" name="userID" class="form-control" maxlength="20" autofocus
                           value="<c:out value='${requestScope.FORM.userID}'/>">
                    <span class="help-block"><c:out value="${requestScope.ERROR.userIDError}"/></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.fullNameError ? 'has-error' : ''}">
                    <label for="fullName" class="control-label">Full name</label>
                    <input id="fullName" type="text" name="fullName" class="form-control" maxlength="50"
                           value="<c:out value='${requestScope.FORM.fullName}'/>">
                    <span class="help-block"><c:out value="${requestScope.ERROR.fullNameError}"/></span>
                </div>
                <div class="row">
                    <div class="col-sm-7 form-group ${not empty requestScope.ERROR.emailError ? 'has-error' : ''}">
                        <label for="email" class="control-label">Email (optional)</label>
                        <input id="email" type="text" name="email" class="form-control" maxlength="100"
                               value="<c:out value='${requestScope.FORM.email}'/>">
                        <span class="help-block"><c:out value="${requestScope.ERROR.emailError}"/></span>
                    </div>
                    <div class="col-sm-5 form-group ${not empty requestScope.ERROR.phoneError ? 'has-error' : ''}">
                        <label for="phone" class="control-label">Phone (optional)</label>
                        <input id="phone" type="text" name="phone" class="form-control" maxlength="11"
                               value="<c:out value='${requestScope.FORM.phone}'/>">
                        <span class="help-block"><c:out value="${requestScope.ERROR.phoneError}"/></span>
                    </div>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.passwordError ? 'has-error' : ''}">
                    <label for="password" class="control-label">Password</label>
                    <input id="password" type="password" name="password" class="form-control">
                    <span class="help-block"><c:out value="${requestScope.ERROR.passwordError}"/></span>
                </div>
                <div class="form-group ${not empty requestScope.ERROR.confirmError ? 'has-error' : ''}">
                    <label for="confirm" class="control-label">Confirm password</label>
                    <input id="confirm" type="password" name="confirm" class="form-control">
                    <span class="help-block"><c:out value="${requestScope.ERROR.confirmError}"/></span>
                </div>
                <button type="submit" name="action" value="Register" class="btn btn-brass btn-block btn-lg">Create account</button>
                <p class="login-link">Already have an account? <a href="login.jsp"><strong>Sign in</strong></a></p>
            </form>
        </div>
    </body>
</html>
