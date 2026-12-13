package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import lms.model.UserDao;
import lms.model.UserDto;
import lms.model.UserError;

@WebServlet(name = "LoginController", urlPatterns = {"/LoginController"})
public class LoginController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String userID = param(request, "userID");
        String password = request.getParameter("password");
        UserError error = new UserError();
        boolean valid = true;
        if (userID.isEmpty()) {
            error.setUserIDError("Username is required.");
            valid = false;
        }
        if (password == null || password.isEmpty()) {
            error.setPasswordError("Password is required.");
            valid = false;
        }
        if (valid) {
            UserDto user = new UserDao().checkLogin(userID, password);
            if (user == null) {
                error.setLoginError("Invalid username or password.");
            } else if (!user.isActive()) {
                error.setLoginError("This account is locked. Please contact the librarian.");
            } else {
                HttpSession old = request.getSession(false);
                if (old != null) {
                    old.invalidate(); // new session id after login (prevents session fixation)
                }
                request.getSession(true).setAttribute("USER", user);
                return "SearchBookController";
            }
        }
        request.setAttribute("ERROR", error);
        request.setAttribute("userID", userID);
        return "login.jsp";
    }
}
