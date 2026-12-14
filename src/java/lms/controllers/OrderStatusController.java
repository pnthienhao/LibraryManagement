package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.OrderDao;

/**
 * Moves an order to CONFIRMED, COMPLETED or CANCELLED. The DAO decides whether
 * the move is allowed for this user.
 */
@WebServlet(name = "OrderStatusController", urlPatterns = {"/OrderStatusController"})
public class OrderStatusController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        String to = param(request, "to");
        String reason = new OrderDao().changeStatus(id, to, currentUser(request));
        if (reason != null) {
            fail(request, reason);
        } else if ("CANCELLED".equals(to)) {
            request.setAttribute("MSG", "Order #" + id + " was cancelled and the books went back in stock.");
        } else {
            request.setAttribute("MSG", "Order #" + id + " is now " + to.toLowerCase() + ".");
        }
        return "OrderListController";
    }
}
