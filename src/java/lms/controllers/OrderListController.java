package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.OrderDao;
import lms.model.UserDto;

@WebServlet(name = "OrderListController", urlPatterns = {"/OrderListController"})
public class OrderListController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto user = currentUser(request);
        request.setAttribute("LIST", new OrderDao().list(user.isAdmin() ? null : user.getUserID()));
        return "orders.jsp";
    }
}
