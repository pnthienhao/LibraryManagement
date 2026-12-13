package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.Cart;

@WebServlet(name = "UpdateCartController", urlPatterns = {"/UpdateCartController"})
public class UpdateCartController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        int quantity = toInt(param(request, "quantity"), -1);
        Cart cart = cart(request);
        if (request.getParameter("remove") != null) {
            cart.update(id, 0);
            request.setAttribute("MSG", "Removed from your cart.");
        } else if (quantity < 1) {
            fail(request, "Quantity must be a whole number of 1 or more. Use Remove to take a book out of the cart.");
        } else {
            BookDto book = new BookDao().getById(id);
            if (book == null) {
                cart.update(id, 0);
                fail(request, "This book is no longer on sale, so it was removed from your cart.");
            } else if (quantity > book.getStock()) {
                // refuse the change: the cart keeps the quantity it had before
                fail(request, "Only " + book.getStock() + " copies of \"" + book.getTitle()
                        + "\" are in stock, so the quantity was not changed. Choose " + book.getStock() + " or fewer.");
            } else {
                cart.update(id, quantity);
                request.setAttribute("MSG", "Cart updated.");
            }
        }
        return "ViewCartController";
    }
}
