package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.Cart;
import lms.model.CartItem;

@WebServlet(name = "AddToCartController", urlPatterns = {"/AddToCartController"})
public class AddToCartController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        BookDto book = new BookDao().getById(id);
        Cart cart = cart(request);
        if (book == null) {
            fail(request, "That book is no longer available.");
        } else {
            CartItem inCart = cart.get(id);
            int already = inCart == null ? 0 : inCart.getQuantity();
            if (book.getStock() - already <= 0) {
                fail(request, "No more copies of this book are available for sale.");
            } else {
                cart.add(book, 1);
                request.setAttribute("MSG", "Added \"" + book.getTitle() + "\" to your cart.");
            }
        }
        return "SearchBookController";
    }
}
