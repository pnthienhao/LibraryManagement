package lms.controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.BookError;
import lms.model.BookFilter;
import lms.model.Cart;
import lms.model.CartItem;
import lms.model.UserError;
import lms.model.UserDto;

/**
 * Shared skeleton of every sub-controller: run handle(), log errors, always
 * forward to the returned url.
 */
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
            if (request.getSession().getAttribute("USER") == null) {
                UserError signedOut = new UserError(); // login.jsp and register.jsp read UserError fields
                signedOut.setLoginError("Something went wrong. Please try again.");
                signedOut.setMessage("Something went wrong. Please try again.");
                request.setAttribute("ERROR", signedOut);
                url = "login.jsp";
            } else {
                request.setAttribute("ERROR", new BookError("Something went wrong. Please try again."));
                url = "search.jsp";
            }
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

    private static final int BAD_PRICE = -2;

    /**
     * Blank = -1 (no limit), a valid price = the number, anything else =
     * BAD_PRICE.
     */
    private static int price(String text) {
        if (text.isEmpty()) {
            return -1;
        }
        int n = toInt(text, BAD_PRICE);
        return n < 0 || n > 10000000 ? BAD_PRICE : n;
    }

    /**
     * Reads search / filter / sort / page from the request and exposes it to
     * the JSP as FILTER.
     */
    protected static BookFilter filter(HttpServletRequest request) {
        BookFilter f = new BookFilter();
        String kw = param(request, "kw");
        f.setKw(kw.length() > 100 ? kw.substring(0, 100) : kw);
        f.setCat(Math.max(0, toInt(param(request, "cat"), 0)));
        String sort = param(request, "sort");
        f.setSort(BookFilter.SORTS.contains(sort) ? sort : "newest");
        int min = price(param(request, "minPrice"));
        int max = price(param(request, "maxPrice"));
        if (min == BAD_PRICE || max == BAD_PRICE) {
            f.setPriceError("Enter prices as whole numbers from 0 to 10,000,000.");
        } else if (min >= 0 && max >= 0 && min > max) {
            f.setPriceError("The lowest price cannot be higher than the highest price.");
        }
        f.setMinPrice(min == BAD_PRICE ? -1 : min);
        f.setMaxPrice(max == BAD_PRICE ? -1 : max);
        String avail = param(request, "avail");
        f.setAvail("borrow".equals(avail) || "buy".equals(avail) ? avail : "");
        f.setPage(Math.max(1, toInt(param(request, "page"), 1)));
        request.setAttribute("FILTER", f);
        return f;
    }

    /**
     * The shopping cart of the current session (created on first use).
     */
    protected static Cart cart(HttpServletRequest request) {
        Cart cart = (Cart) request.getSession().getAttribute("CART");
        if (cart == null) {
            cart = new Cart();
            request.getSession().setAttribute("CART", cart);
        }
        return cart;
    }

    /**
     * Refreshes every cart line with the stock that is in the database right
     * now.
     *
     * @return a message about the first line that asks for more than is in
     * stock, or null when the whole cart can be paid
     */
    protected static String checkCartStock(Cart cart) throws Exception {
        BookDao dao = new BookDao();
        String problem = null;
        for (CartItem item : cart.getItems()) {
            BookDto book = dao.getById(item.getBookId());
            int stock = book == null ? 0 : book.getStock();
            item.setAvailable(stock);
            if (problem == null && item.getQuantity() > stock) {
                problem = stock == 0
                        ? "\"" + item.getTitle() + "\" is not on sale any more. Remove it from your cart."
                        : "Only " + stock + " copies of \"" + item.getTitle() + "\" are in stock, but your cart has "
                        + item.getQuantity() + ". Lower the quantity to " + stock + " or less.";
            }
        }
        return problem;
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
