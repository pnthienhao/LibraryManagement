package lms.controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import lms.model.BookError;
import lms.model.UserDto;

public class MainController extends HttpServlet {

    private static final String LOGIN_PAGE = "login.jsp";
    private static final String HOME = "SearchBookController";

    private String denied(HttpServletRequest request, String message) {
        request.setAttribute("ERROR", new BookError(message));
        return HOME;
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
                url = "Login".equals(action) ? "LoginController" : LOGIN_PAGE;
            } else {
                String noAdmin = "Only librarians can do that.";
                String noCart = "Librarians do not have a shopping cart.";
                switch (action) {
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
                    case "Borrow":
                        url = user.isAdmin() ? denied(request, "Librarians cannot borrow books.") : "BorrowController";
                        break;
                    case "NewBook":
                    case "Edit":
                        url = user.isAdmin() ? "EditBookController" : denied(request, noAdmin);
                        break;
                    case "Save":
                        url = user.isAdmin() ? "SaveBookController" : denied(request, noAdmin);
                        break;
                    case "Delete":
                        url = user.isAdmin() ? "DeleteBookController" : denied(request, noAdmin);
                        break;
                    case "AddToCart":
                        url = user.isAdmin() ? denied(request, noCart) : "AddToCartController";
                        break;
                    case "UpdateCart":
                        url = user.isAdmin() ? denied(request, noCart) : "UpdateCartController";
                        break;
                    case "Cart":
                        url = user.isAdmin() ? denied(request, noCart) : "ViewCartController";
                        break;
                    case "Checkout":
                        url = user.isAdmin() ? denied(request, noCart) : "CheckoutController";
                        break;
                    case "Pay":
                        url = user.isAdmin() ? denied(request, noCart) : "PayController";
                        break;
                    case "Orders":
                        url = "OrderListController";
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
