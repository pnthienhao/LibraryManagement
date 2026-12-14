package lms.controllers;

import java.util.Locale;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LoanDao;
import lms.model.UserDto;

/**
 * A member pays their own late fee online (simulated), or the librarian marks
 * it as collected at the desk.
 */
@WebServlet(name = "PayFineController", urlPatterns = {"/PayFineController"})
public class PayFineController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto user = currentUser(request);
        int fine = new LoanDao().payFine(toInt(param(request, "id"), 0), user.isAdmin() ? null : user.getUserID());
        if (fine < 0) {
            fail(request, "There is no unpaid late fee here. It may already be paid, or it is not yours.");
        } else {
            String amount = String.format(Locale.US, "%,d", fine);
            request.setAttribute("MSG", user.isAdmin()
                    ? "Late fee of " + amount + " ₫ marked as collected."
                    : "Late fee of " + amount + " ₫ paid. Thank you!");
        }
        return "LoanListController";
    }
}
