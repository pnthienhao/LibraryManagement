package lms.model;

import java.io.Serializable;

/** Holds every error message of the login form. Sent to the JSP as a request attribute (never in session). */
public class UserError implements Serializable {

    private String userIDError = "";
    private String passwordError = "";
    private String loginError = "";

    public UserError() {
    }

    public String getUserIDError() { return userIDError; }
    public void setUserIDError(String userIDError) { this.userIDError = userIDError; }
    public String getPasswordError() { return passwordError; }
    public void setPasswordError(String passwordError) { this.passwordError = passwordError; }
    public String getLoginError() { return loginError; }
    public void setLoginError(String loginError) { this.loginError = loginError; }
}
