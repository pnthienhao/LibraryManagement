package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "CheckoutController", urlPatterns = {"/CheckoutController"})
public class CheckoutController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (cart(request).isEmpty()) {
            fail(request, "Your cart is empty.");
            return "ViewCartController";
        }
        String problem = checkCartStock(cart(request));
        if (problem != null) {
            fail(request, problem);
            return "ViewCartController";
        }
        request.setAttribute("DELIVERY", "PICKUP");
        return "checkout.jsp";
    }
}
