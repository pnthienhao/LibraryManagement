package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.UserDao;

/**
 * Librarian: list members (Users) and lock or unlock an account (ToggleUser).
 */
@WebServlet(name = "UserListController", urlPatterns = {"/UserListController"})
public class UserListController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDao dao = new UserDao();
        if ("ToggleUser".equals(param(request, "action"))) {
            boolean unlock = "unlock".equals(param(request, "to"));
            if (dao.setActive(param(request, "userID"), unlock)) {
                request.setAttribute("MSG", "Account " + (unlock ? "unlocked." : "locked."));
            } else {
                fail(request, "Librarian accounts cannot be locked.");
            }
        }
        String keyword = param(request, "kw");
        request.setAttribute("KW", keyword);
        request.setAttribute("LIST", dao.search(keyword));
        return "users.jsp";
    }
}
