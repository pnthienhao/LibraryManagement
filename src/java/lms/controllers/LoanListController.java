package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;
import lms.model.UserDto;

@WebServlet(name = "LoanListController", urlPatterns = {"/LoanListController"})
public class LoanListController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto user = currentUser(request);
        request.setAttribute("LIST", new LoanDao().list(user.isAdmin() ? null : user.getUserID()));
        return "loans.jsp";
    }
}
