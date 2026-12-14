package lms.controllers;

import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;
import lms.model.LoanDto;
import lms.model.UserDto;

@WebServlet(name = "LoanListController", urlPatterns = {"/LoanListController"})
public class LoanListController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto user = currentUser(request);
        List<LoanDto> loans = new LoanDao().list(user.isAdmin() ? null : user.getUserID());
        request.setAttribute("LIST", loans);
        if (!user.isAdmin()) { // what stops this member from borrowing, shown as a banner on the page
            long feesDue = 0;
            int overdue = 0;
            for (LoanDto loan : loans) {
                if (loan.isFineDue()) {
                    feesDue += loan.getFine();
                }
                if (loan.isOverdue()) {
                    overdue++;
                }
            }
            request.setAttribute("FINES_DUE", feesDue);
            request.setAttribute("OVERDUE_COUNT", overdue);
        }
        return "loans.jsp";
    }
}
