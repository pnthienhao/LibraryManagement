package lms.controllers;

import java.util.Locale;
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
        int fine = new LoanDao().returnBook(toInt(param(request, "id"), 0), owner);
        if (fine < 0) {
            fail(request, "This loan was already returned or is not yours.");
        } else if (fine > 0) {
            request.setAttribute("MSG", "Book returned. Late fee: " + String.format(Locale.US, "%,d", fine) + " ₫. Pay it in the list below before you borrow again.");
        } else {
            request.setAttribute("MSG", "Book returned. Thank you!");
        }
        return "LoanListController";
    }
}
