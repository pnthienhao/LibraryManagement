package lms.controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookError;
import lms.model.Cart;
import lms.model.UserDto;

/** Shared skeleton of every sub-controller: run handle(), log errors, always forward to the returned url. */
public abstract class BaseController extends HttpServlet {

    protected abstract String handle(HttpServletRequest request, HttpServletResponse response) throws Exception;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        String url = "SearchBookController";
        try {
            url = handle(request, response);
        } catch (Exception e) {
            log("error at " + getClass().getSimpleName() + ": " + e.toString());
            request.setAttribute("ERROR", new BookError("Something went wrong. Please try again."));
            url = "search.jsp";
        } finally {
            request.getRequestDispatcher(url).forward(request, response);
        }
    }

    protected static String param(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected static int toInt(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    protected static UserDto currentUser(HttpServletRequest request) {
        return (UserDto) request.getSession().getAttribute("USER");
    }

    /** The shopping cart of the current session (created on first use). */
    protected static Cart cart(HttpServletRequest request) {
        Cart cart = (Cart) request.getSession().getAttribute("CART");
        if (cart == null) {
            cart = new Cart();
            request.getSession().setAttribute("CART", cart);
        }
        return cart;
    }

    protected static void fail(HttpServletRequest request, String message) {
        request.setAttribute("ERROR", new BookError(message));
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
}
