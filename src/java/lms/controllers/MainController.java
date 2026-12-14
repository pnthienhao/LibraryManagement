package lms.controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import lms.model.BookError;
import lms.model.UserDto;

/**
 * Front controller: every request comes here with an "action", the role is
 * checked, then we forward.
 */
public class MainController extends HttpServlet {

    private static final String LOGIN_PAGE = "login.jsp";
    private static final String HOME = "SearchBookController";

    private String denied(HttpServletRequest request, String message) {
        request.setAttribute("ERROR", new BookError(message));
        return HOME;
    }

    private String adminOnly(UserDto user, HttpServletRequest request, String controller) {
        return user.isAdmin() ? controller : denied(request, "Only librarians can do that.");
    }

    private String memberOnly(UserDto user, HttpServletRequest request, String controller) {
        return user.isAdmin() ? denied(request, "Librarians cannot borrow or buy books.") : controller;
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8"); // must run before the first getParameter()
        response.setContentType("text/html;charset=UTF-8");
        String url = LOGIN_PAGE;
        try {
            String action = request.getParameter("action");
            if (action == null) {
                action = "";
            }
            HttpSession session = request.getSession(false);
            UserDto user = session == null ? null : (UserDto) session.getAttribute("USER");
            if (user == null) {
                // not signed in: only login and register are allowed
                switch (action) {
                    case "Login":
                        url = "LoginController";
                        break;
                    case "Register":
                        url = "RegisterController";
                        break;
                    default:
                        url = LOGIN_PAGE;
                        break;
                }
            } else {
                switch (action) {
                    // everyone
                    case "Logout":
                        url = "LogoutController";
                        break;
                    case "Search":
                        url = HOME;
                        break;
                    case "Loans":
                        url = "LoanListController";
                        break;
                    case "Return":
                        url = "ReturnController";
                        break;
                    case "PayFine":
                        url = "PayFineController";
                        break;
                    case "Orders":
                        url = "OrderListController";
                        break;
                    case "OrderStatus":
                        url = "OrderStatusController";
                        break;
                    case "Profile":
                    case "UpdateProfile":
                    case "ChangePassword":
                        url = "ProfileController";
                        break;
                    // members
                    case "Borrow":
                        url = memberOnly(user, request, "BorrowController");
                        break;
                    case "Renew":
                        url = memberOnly(user, request, "RenewController");
                        break;
                    case "AddToCart":
                        url = memberOnly(user, request, "AddToCartController");
                        break;
                    case "UpdateCart":
                        url = memberOnly(user, request, "UpdateCartController");
                        break;
                    case "Cart":
                        url = memberOnly(user, request, "ViewCartController");
                        break;
                    case "Checkout":
                        url = memberOnly(user, request, "CheckoutController");
                        break;
                    case "Pay":
                        url = memberOnly(user, request, "PayController");
                        break;
                    // librarians
                    case "NewBook":
                    case "Edit":
                        url = adminOnly(user, request, "EditBookController");
                        break;
                    case "Save":
                        url = adminOnly(user, request, "SaveBookController");
                        break;
                    case "Delete":
                        url = adminOnly(user, request, "DeleteBookController");
                        break;
                    case "Users":
                    case "ToggleUser":
                        url = adminOnly(user, request, "UserListController");
                        break;
                    case "Lookup":
                    case "LookupSave":
                    case "LookupToggle":
                        url = adminOnly(user, request, "LookupController");
                        break;
                    case "Dashboard":
                        url = adminOnly(user, request, "DashboardController");
                        break;
                    default:
                        url = HOME;
                        break;
                }
            }
        } catch (Exception e) {
            log("error at MainController: " + e.toString());
        } finally {
            request.getRequestDispatcher(url).forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Front controller: dispatches by action and checks role";
    }
}
