package lms.controllers;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Only runs for DIRECT requests (a forward from MainController skips it). So: -
 * typing /SaveBookController in the address bar is refused, every action has to
 * pass MainController; - opening a JSP without being logged in redirects to
 * login.jsp (login and register pages stay public).
 */
@WebFilter(filterName = "AccessFilter", urlPatterns = {"*.jsp",
    "/LoginController", "/LogoutController", "/RegisterController", "/ProfileController",
    "/SearchBookController", "/EditBookController", "/SaveBookController", "/DeleteBookController",
    "/BorrowController", "/RenewController", "/ReturnController", "/PayFineController", "/LoanListController",
    "/AddToCartController", "/UpdateCartController", "/ViewCartController", "/CheckoutController", "/PayController",
    "/OrderListController", "/OrderStatusController",
    "/UserListController", "/LookupController", "/DashboardController"})
public class AccessFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        if (path.endsWith("Controller")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        HttpSession session = req.getSession(false);
        boolean logged = session != null && session.getAttribute("USER") != null;
        boolean publicPage = path.equals("/login.jsp") || path.equals("/register.jsp");
        if (publicPage || logged) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }
}
