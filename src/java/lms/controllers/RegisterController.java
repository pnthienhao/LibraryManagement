package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.UserDao;
import lms.model.UserDto;
import lms.model.UserError;

@WebServlet(name = "RegisterController", urlPatterns = {"/RegisterController"})
public class RegisterController extends BaseController {

    /**
     * ASCII only: the email column is VARCHAR, so accented letters would be
     * stored as "?".
     */
    static final String EMAIL = "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$";

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto form = new UserDto();
        form.setUserID(param(request, "userID"));
        form.setFullName(param(request, "fullName"));
        form.setEmail(param(request, "email"));
        form.setPhone(param(request, "phone"));
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        UserDao dao = new UserDao();
        UserError error = new UserError();
        boolean valid = true;

        if (!form.getUserID().matches("[A-Za-z0-9_]{4,20}")) {
            error.setUserIDError("Use 4 to 20 letters, digits or underscores.");
            valid = false;
        } else if (dao.exists(form.getUserID())) {
            error.setUserIDError("This username is already taken.");
            valid = false;
        }
        if (form.getFullName().isEmpty() || form.getFullName().length() > 50) {
            error.setFullNameError("Enter your full name (up to 50 characters).");
            valid = false;
        }
        if (!form.getEmail().isEmpty() && (form.getEmail().length() > 100 || !form.getEmail().matches(EMAIL))) {
            error.setEmailError("Enter a valid email address.");
            valid = false;
        }
        if (!form.getPhone().isEmpty() && !form.getPhone().matches("\\d{9,11}")) {
            error.setPhoneError("Enter 9 to 11 digits.");
            valid = false;
        }
        if (password == null || password.length() < 6 || password.length() > 50) {
            error.setPasswordError("Use 6 to 50 characters.");
            valid = false;
        } else if (!password.equals(confirm)) {
            error.setConfirmError("The two passwords do not match.");
            valid = false;
        }
        if (!valid) {
            request.setAttribute("ERROR", error);
            request.setAttribute("FORM", form);
            return "register.jsp";
        }
        form.setEmail(form.getEmail().isEmpty() ? null : form.getEmail());
        form.setPhone(form.getPhone().isEmpty() ? null : form.getPhone());
        dao.register(form, password);
        request.setAttribute("MSG", "Account created. You can sign in now.");
        request.setAttribute("userID", form.getUserID());
        return "login.jsp";
    }
}
