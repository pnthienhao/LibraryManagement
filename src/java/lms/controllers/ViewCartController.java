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
        return "cart.jsp";
    }
}
