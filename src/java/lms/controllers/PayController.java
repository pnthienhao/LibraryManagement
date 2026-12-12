package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.Cart;
import lms.model.OrderDao;
import lms.model.OrderException;

@WebServlet(name = "PayController", urlPatterns = {"/PayController"})
public class PayController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Cart cart = cart(request);
        if (cart.isEmpty()) {
            fail(request, "Your cart is empty.");
            return "cart.jsp";
        }
        try {
            // Demo store: the payment itself is assumed to succeed.
            int orderId = new OrderDao().checkout(currentUser(request).getUserID(), cart);
            cart.clear();
            request.setAttribute("MSG", "Payment successful! Order #" + orderId + " is confirmed.");
            return "OrderListController";
        } catch (OrderException e) {
            fail(request, e.getMessage()); // cart is kept, the member can fix it and try again
            return "cart.jsp";
        }
    }
}
