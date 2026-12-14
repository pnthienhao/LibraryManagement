package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;

@WebServlet(name = "RenewController", urlPatterns = {"/RenewController"})
public class RenewController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (new LoanDao().renew(toInt(param(request, "id"), 0), currentUser(request).getUserID())) {
            request.setAttribute("MSG", "Loan extended by " + LoanDao.RENEW_DAYS + " days.");
        } else {
            fail(request, "This loan cannot be renewed. It was already renewed once, it is overdue, or you have an unpaid late fee.");
        }
        return "LoanListController";
    }
}
