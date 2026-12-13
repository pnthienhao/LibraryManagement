<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>My profile · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>My profile</h2></div>
            <div class="row">
                <div class="col-md-6">
                    <form class="panel" action="MainController" method="post">
                        <h3>Details</h3>
                        <div class="form-group">
                            <label class="control-label">Username</label>
                            <input type="text" class="form-control" value="<c:out value='${requestScope.USERINFO.userID}'/>" disabled>
                            <span class="help-block">${requestScope.USERINFO.roleID == 'AD' ? 'Librarian' : 'Member'} account. The username cannot be changed.</span>
                        </div>
                        <div class="form-group ${not empty requestScope.ERROR.fullNameError ? 'has-error' : ''}">
                            <label for="fullName" class="control-label">Full name</label>
                            <input id="fullName" type="text" name="fullName" class="form-control" maxlength="50"
                                   value="<c:out value='${requestScope.USERINFO.fullName}'/>">
                            <span class="help-block"><c:out value="${requestScope.ERROR.fullNameError}"/></span>
                        </div>
                        <div class="form-group ${not empty requestScope.ERROR.emailError ? 'has-error' : ''}">
                            <label for="email" class="control-label">Email</label>
                            <input id="email" type="text" name="email" class="form-control" maxlength="100"
                                   value="<c:out value='${requestScope.USERINFO.email}'/>">
                            <span class="help-block"><c:out value="${requestScope.ERROR.emailError}"/></span>
                        </div>
                        <div class="form-group ${not empty requestScope.ERROR.phoneError ? 'has-error' : ''}">
                            <label for="phone" class="control-label">Phone</label>
                            <input id="phone" type="text" name="phone" class="form-control" maxlength="11"
                                   value="<c:out value='${requestScope.USERINFO.phone}'/>">
                            <span class="help-block"><c:out value="${requestScope.ERROR.phoneError}"/></span>
                        </div>
                        <button type="submit" name="action" value="UpdateProfile" class="btn btn-brass">Save changes</button>
                    </form>
                </div>
                <div class="col-md-6">
                    <form class="panel" action="MainController" method="post">
                        <h3>Change password</h3>
                        <div class="form-group ${not empty requestScope.ERROR.oldPasswordError ? 'has-error' : ''}">
                            <label for="oldPassword" class="control-label">Current password</label>
                            <input id="oldPassword" type="password" name="oldPassword" class="form-control">
                            <span class="help-block"><c:out value="${requestScope.ERROR.oldPasswordError}"/></span>
                        </div>
                        <div class="form-group ${not empty requestScope.ERROR.passwordError ? 'has-error' : ''}">
                            <label for="newPassword" class="control-label">New password</label>
                            <input id="newPassword" type="password" name="newPassword" class="form-control">
                            <span class="help-block"><c:out value="${requestScope.ERROR.passwordError}"/></span>
                        </div>
                        <div class="form-group ${not empty requestScope.ERROR.confirmError ? 'has-error' : ''}">
                            <label for="confirm" class="control-label">Confirm new password</label>
                            <input id="confirm" type="password" name="confirm" class="form-control">
                            <span class="help-block"><c:out value="${requestScope.ERROR.confirmError}"/></span>
                        </div>
                        <button type="submit" name="action" value="ChangePassword" class="btn btn-spruce">Change password</button>
                    </form>
                </div>
            </div>
        </div>
    </body>
</html>
