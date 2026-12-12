package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;
import lms.model.UserDto;

@WebServlet(name = "ReturnController", urlPatterns = {"/ReturnController"})
public class ReturnController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto user = currentUser(request);
        String owner = user.isAdmin() ? null : user.getUserID();
        if (new LoanDao().returnBook(toInt(param(request, "id"), 0), owner)) {
            request.setAttribute("MSG", "Book returned. Thank you!");
        } else {
            fail(request, "This loan was already returned or is not yours.");
        }
        return "LoanListController";
    }
}
