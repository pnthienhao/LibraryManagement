<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Manage · FPT University Library</title>
        <link rel="stylesheet" href="styles/bootstrap.min.css">
        <link rel="stylesheet" href="styles/library.css">
    </head>
    <body>
        <%@include file="welcome.jsp" %>
        <div class="container">
            <div class="page-head"><h2>Manage ${requestScope.TYPE == 'author' ? 'authors' : 'categories'}</h2></div>
            <div class="tabs-lite">
                <a class="${requestScope.TYPE == 'category' ? 'on' : ''}" href="MainController?action=Lookup&type=category">Categories</a>
                <a class="${requestScope.TYPE == 'author' ? 'on' : ''}" href="MainController?action=Lookup&type=author">Authors</a>
            </div>
            <form class="panel lock-form" action="MainController" method="post" style="align-items:center">
                <input type="hidden" name="action" value="LookupSave">
                <input type="hidden" name="type" value="${requestScope.TYPE}">
                <input type="hidden" name="id" value="0">
                <input type="text" name="name" class="form-control" placeholder="New ${requestScope.TYPE == 'author' ? 'author' : 'category'} name">
                <button type="submit" class="btn btn-brass">Add</button>
            </form>
            <div class="table-responsive">
                <table class="table table-lib">
                    <thead><tr><th>Name</th><th>Books using it</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach var="x" items="${requestScope.LIST}">
                            <tr class="${x.status == 1 ? '' : 'row-off'}">
                                <td class="spine">
                                    <form class="lock-form" action="MainController" method="post">
                                        <input type="hidden" name="action" value="LookupSave">
                                        <input type="hidden" name="type" value="${requestScope.TYPE}">
                                        <input type="hidden" name="id" value="${x.id}">
                                        <input type="text" name="name" class="form-control input-sm" value="<c:out value='${x.name}'/>">
                                        <button type="submit" class="btn btn-line btn-sm">Rename</button>
                                    </form>
                                </td>
                                <td>${x.used}</td>
                                <td><span class="label ${x.status == 1 ? 'label-success' : 'label-default'}">${x.status == 1 ? 'Active' : 'Disabled'}</span></td>
                                <td class="text-right">
                                    <form class="inline-form" action="MainController" method="post">
                                        <input type="hidden" name="action" value="LookupToggle">
                                        <input type="hidden" name="type" value="${requestScope.TYPE}">
                                        <input type="hidden" name="id" value="${x.id}">
                                        <c:choose>
                                            <c:when test="${x.status == 1}">
                                                <button type="submit" name="to" value="disable" class="btn btn-default btn-xs">Disable</button>
                                            </c:when>
                                            <c:otherwise>
                                                <button type="submit" name="to" value="enable" class="btn btn-brass btn-xs">Enable</button>
                                            </c:otherwise>
                                        </c:choose>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <p class="sub" style="margin-top:12px">A disabled item no longer appears in the book form. It cannot be disabled while active books still use it.</p>
        </div>
    </body>
</html>
