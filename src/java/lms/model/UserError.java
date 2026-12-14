package lms.model;

import java.io.Serializable;

/**
 * Error messages for the login, register and profile forms. Sent to the JSP as
 * a request attribute.
 */
public class UserError implements Serializable {

    private String userIDError = "";
    private String fullNameError = "";
    private String emailError = "";
    private String phoneError = "";
    private String oldPasswordError = "";
    private String passwordError = "";
    private String confirmError = "";
    private String loginError = "";
    private String message = "";

    public UserError() {
    }

    public String getUserIDError() {
        return userIDError;
    }

    public void setUserIDError(String v) {
        this.userIDError = v;
    }

    public String getFullNameError() {
        return fullNameError;
    }

    public void setFullNameError(String v) {
        this.fullNameError = v;
    }

    public String getEmailError() {
        return emailError;
    }

    public void setEmailError(String v) {
        this.emailError = v;
    }

    public String getPhoneError() {
        return phoneError;
    }

    public void setPhoneError(String v) {
        this.phoneError = v;
    }

    public String getOldPasswordError() {
        return oldPasswordError;
    }

    public void setOldPasswordError(String v) {
        this.oldPasswordError = v;
    }

    public String getPasswordError() {
        return passwordError;
    }

    public void setPasswordError(String v) {
        this.passwordError = v;
    }

    public String getConfirmError() {
        return confirmError;
    }

    public void setConfirmError(String v) {
        this.confirmError = v;
    }

    public String getLoginError() {
        return loginError;
    }

    public void setLoginError(String v) {
        this.loginError = v;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String v) {
        this.message = v;
    }
}
