package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


@WebServlet(name = "ViewCartController", urlPatterns = {"/ViewCartController"})
public class ViewCartController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (request.getParameter("cancelled") != null) {
            request.setAttribute("MSG", "Payment cancelled. Your books are still in your cart.");
        }
        String problem = checkCartStock(cart(request));
        if (problem != null && request.getAttribute("ERROR") == null) {
            fail(request, problem);
        }
        request.setAttribute("CART_OK", problem == null); // the Checkout button is disabled when false
        return "cart.jsp";
    }
}
