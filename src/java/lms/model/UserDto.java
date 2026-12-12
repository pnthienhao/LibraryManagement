package lms.model;

import java.io.Serializable;

public class UserDto implements Serializable {

    private String userID;
    private String fullName;
    private String roleID;
    private String password;

    public UserDto() {
        this.roleID = "MB";
    }

    public UserDto(String userID, String fullName, String roleID, String password) {
        this.userID = userID;
        this.fullName = fullName;
        this.roleID = roleID;
        this.password = password;
    }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRoleID() { return roleID; }
    public void setRoleID(String roleID) { this.roleID = roleID; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isAdmin() {
        return "AD".equals(roleID);
    }
}
