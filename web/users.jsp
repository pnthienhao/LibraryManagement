<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Users · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>Users <small>${requestScope.LIST.size()} shown</small></h2></div>
            <form class="search-bar lock-form" action="MainController" method="get" style="margin-bottom:18px">
                <input type="hidden" name="action" value="Users">
                <input type="text" name="kw" class="form-control" placeholder="Search by username or name"
                       value="<c:out value='${requestScope.KW}'/>">
                <button type="submit" class="btn btn-spruce">Search</button>
            </form>
            <div class="table-responsive">
                <table class="table table-lib">
                    <thead><tr><th>Username</th><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach var="u" items="${requestScope.LIST}">
                            <tr class="${u.active ? '' : 'row-off'}">
                                <td class="spine"><strong><c:out value="${u.userID}"/></strong></td>
                                <td><c:out value="${u.fullName}"/></td>
                                <td><c:out value="${u.email}"/></td>
                                <td><c:out value="${u.phone}"/></td>
                                <td>${u.admin ? 'Librarian' : 'Member'}</td>
                                <td><span class="label ${u.active ? 'label-success' : 'label-danger'}">${u.active ? 'Active' : 'Locked'}</span></td>
                                <td class="text-right">
                                    <c:if test="${not u.admin}">
                                        <form class="inline-form" action="MainController" method="post">
                                            <input type="hidden" name="action" value="ToggleUser">
                                            <input type="hidden" name="userID" value="<c:out value='${u.userID}'/>">
                                            <input type="hidden" name="kw" value="<c:out value='${requestScope.KW}'/>">
                                            <c:choose>
                                                <c:when test="${u.active}">
                                                    <button type="submit" name="to" value="lock" class="btn btn-default btn-xs"
                                                            onclick="return confirm('Lock this account? They will not be able to sign in.')">Lock</button>
                                                </c:when>
                                                <c:otherwise>
                                                    <button type="submit" name="to" value="unlock" class="btn btn-brass btn-xs">Unlock</button>
                                                </c:otherwise>
                                            </c:choose>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </body>
</html>
