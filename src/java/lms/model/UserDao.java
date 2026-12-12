package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import lms.utils.DbUtils;
import lms.utils.PasswordUtils;

public class UserDao {

    /** Returns the user (without password) or null when the credentials are wrong or the account is disabled. */
    public UserDto checkLogin(String userID, String password) throws Exception {
        String sql = "SELECT fullName, roleID FROM tblUsers WHERE userID = ? AND password = ? AND status = 1";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            ps.setString(2, PasswordUtils.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserDto(userID, rs.getNString("fullName"), rs.getString("roleID").trim(), null);
                }
            }
        }
        return null;
    }
}
