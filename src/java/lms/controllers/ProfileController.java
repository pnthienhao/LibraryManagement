package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.UserDao;
import lms.model.UserDto;
import lms.model.UserError;

/**
 * Profile page: shows it (Profile), saves details (UpdateProfile) or changes
 * the password (ChangePassword).
 */
@WebServlet(name = "ProfileController", urlPatterns = {"/ProfileController"})
public class ProfileController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserDto me = currentUser(request);
        UserDao dao = new UserDao();
        String action = param(request, "action");
        UserDto info = null;
        UserError error = new UserError();

        if ("UpdateProfile".equals(action)) {
            UserDto form = new UserDto();
            form.setUserID(me.getUserID());
            form.setFullName(param(request, "fullName"));
            form.setEmail(param(request, "email"));
            form.setPhone(param(request, "phone"));
            boolean valid = true;
            if (form.getFullName().isEmpty() || form.getFullName().length() > 50) {
                error.setFullNameError("Enter your full name (up to 50 characters).");
                valid = false;
            }
            if (!form.getEmail().isEmpty() && (form.getEmail().length() > 100 || !form.getEmail().matches(RegisterController.EMAIL))) {
                error.setEmailError("Enter a valid email address.");
                valid = false;
            }
            if (!form.getPhone().isEmpty() && !form.getPhone().matches("\\d{9,11}")) {
                error.setPhoneError("Enter 9 to 11 digits.");
                valid = false;
            }
            if (valid) {
                UserDto toSave = new UserDto();
                toSave.setUserID(me.getUserID());
                toSave.setFullName(form.getFullName());
                toSave.setEmail(form.getEmail().isEmpty() ? null : form.getEmail());
                toSave.setPhone(form.getPhone().isEmpty() ? null : form.getPhone());
                dao.updateProfile(toSave);
                me.setFullName(toSave.getFullName()); // the header shows the new name right away
                request.setAttribute("MSG", "Profile saved.");
            } else {
                info = form; // keep what the user typed
            }
        } else if ("ChangePassword".equals(action)) {
            String oldPw = request.getParameter("oldPassword");
            String newPw = request.getParameter("newPassword");
            String confirm = request.getParameter("confirm");
            boolean valid = true;
            if (oldPw == null || oldPw.isEmpty()) {
                error.setOldPasswordError("Enter your current password.");
                valid = false;
            }
            if (newPw == null || newPw.length() < 6 || newPw.length() > 50) {
                error.setPasswordError("Use 6 to 50 characters.");
                valid = false;
            } else if (newPw.equals(oldPw)) {
                error.setPasswordError("The new password must be different.");
                valid = false;
            } else if (!newPw.equals(confirm)) {
                error.setConfirmError("The two passwords do not match.");
                valid = false;
            }
            if (valid) {
                if (dao.changePassword(me.getUserID(), oldPw, newPw)) {
                    request.setAttribute("MSG", "Password changed.");
                } else {
                    error.setOldPasswordError("Your current password is incorrect.");
                }
            }
        }
        request.setAttribute("ERROR", error);
        request.setAttribute("USERINFO", info != null ? info : dao.getById(me.getUserID()));
        return "profile.jsp";
    }
}
