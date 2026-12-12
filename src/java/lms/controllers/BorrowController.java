package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;

@WebServlet(name = "BorrowController", urlPatterns = {"/BorrowController"})
public class BorrowController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String reason = new LoanDao().borrow(currentUser(request).getUserID(), toInt(param(request, "id"), 0));
        if (reason == null) {
            request.setAttribute("MSG", "Borrowed. Please return it within " + LoanDao.LOAN_DAYS + " days.");
        } else {
            fail(request, reason);
        }
        return "SearchBookController";
    }
}
