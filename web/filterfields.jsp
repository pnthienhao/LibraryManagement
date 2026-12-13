<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- Keeps the catalog state (search, category, sort, price, availability, page) inside a form. Static include. --%>
<input type="hidden" name="kw" value="<c:out value='${requestScope.FILTER.kw}'/>">
<input type="hidden" name="cat" value="${requestScope.FILTER.cat}">
<input type="hidden" name="sort" value="${requestScope.FILTER.sort}">
<input type="hidden" name="minPrice" value="${requestScope.FILTER.minPrice < 0 ? '' : requestScope.FILTER.minPrice}">
<input type="hidden" name="maxPrice" value="${requestScope.FILTER.maxPrice < 0 ? '' : requestScope.FILTER.maxPrice}">
<input type="hidden" name="avail" value="${requestScope.FILTER.avail}">
<input type="hidden" name="page" value="${requestScope.FILTER.page}">
