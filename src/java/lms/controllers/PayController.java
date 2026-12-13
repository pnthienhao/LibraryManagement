package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.Cart;
import lms.model.OrderDao;
import lms.model.OrderError;
import lms.model.OrderException;

@WebServlet(name = "PayController", urlPatterns = {"/PayController"})
public class PayController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Cart cart = cart(request);
        if (cart.isEmpty()) {
            fail(request, "Your cart is empty.");
            return "ViewCartController";
        }
        String problem = checkCartStock(cart);
        if (problem != null) {
            fail(request, problem);
            return "ViewCartController";
        }
        String delivery = "DELIVERY".equals(param(request, "delivery")) ? "DELIVERY" : "PICKUP";
        String address = param(request, "address");
        if ("PICKUP".equals(delivery)) {
            address = "";
        } else if (address.length() < 10 || address.length() > 200) {
            OrderError error = new OrderError();
            error.setAddressError("Enter a delivery address (10 to 200 characters).");
            request.setAttribute("ERROR", error);
            request.setAttribute("DELIVERY", delivery);
            request.setAttribute("ADDRESS", address);
            return "checkout.jsp";
        }
        try {
            // Demo store: the payment itself is assumed to succeed. The order starts as PENDING.
            int orderId = new OrderDao().checkout(currentUser(request).getUserID(), cart, delivery,
                    address.isEmpty() ? null : address);
            cart.clear();
            request.setAttribute("MSG", "Payment successful! Order #" + orderId + " is waiting for the librarian to confirm. "
                    + ("DELIVERY".equals(delivery) ? "We will deliver it to your address." : "You can pick it up at the library desk."));
            return "OrderListController";
        } catch (OrderException e) {
            fail(request, e.getMessage()); // cart is kept, the member can fix it and try again
            return "ViewCartController";
        }
    }
}
