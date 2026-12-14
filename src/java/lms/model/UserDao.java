package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;
import lms.utils.PasswordUtils;

public class UserDao {

    private UserDto map(ResultSet rs) throws Exception {
        UserDto u = new UserDto(rs.getString("userID"), rs.getNString("fullName"), rs.getString("roleID").trim(), null);
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setStatus(rs.getBoolean("status") ? 1 : 0);
        return u;
    }

    /**
     * Returns the user (even when locked, the caller checks isActive) or null
     * when the credentials are wrong.
     */
    public UserDto checkLogin(String userID, String password) throws Exception {
        String sql = "SELECT userID, fullName, roleID, email, phone, status FROM tblUsers WHERE userID = ? AND password = ?";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            ps.setString(2, PasswordUtils.sha256(password));
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public UserDto getById(String userID) throws Exception {
        String sql = "SELECT userID, fullName, roleID, email, phone, status FROM tblUsers WHERE userID = ?";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean exists(String userID) throws Exception {
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement("SELECT 1 FROM tblUsers WHERE userID = ?")) {
            ps.setString(1, userID);
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean register(UserDto u, String rawPassword) throws Exception {
        String sql = "INSERT INTO tblUsers(userID, fullName, roleID, password, email, phone, status) VALUES (?,?,'MB',?,?,?,1)";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUserID());
            ps.setNString(2, u.getFullName());
            ps.setString(3, PasswordUtils.sha256(rawPassword));
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPhone());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfile(UserDto u) throws Exception {
        String sql = "UPDATE tblUsers SET fullName = ?, email = ?, phone = ? WHERE userID = ?";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getUserID());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * False when the old password is wrong.
     */
    public boolean changePassword(String userID, String oldPassword, String newPassword) throws Exception {
        String sql = "UPDATE tblUsers SET password = ? WHERE userID = ? AND password = ?";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtils.sha256(newPassword));
            ps.setString(2, userID);
            ps.setString(3, PasswordUtils.sha256(oldPassword));
            return ps.executeUpdate() > 0;
        }
    }

    public List<UserDto> search(String keyword) throws Exception {
        List<UserDto> list = new ArrayList<>();
        String sql = "SELECT userID, fullName, roleID, email, phone, status FROM tblUsers "
                + "WHERE userID LIKE ? OR fullName LIKE ? ORDER BY roleID, userID";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, "%" + keyword + "%");
            ps.setNString(2, "%" + keyword + "%");
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /**
     * Only members can be locked, so the librarian can never lock themselves
     * out.
     */
    public boolean setActive(String userID, boolean active) throws Exception {
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement("UPDATE tblUsers SET status = ? WHERE userID = ? AND roleID = 'MB'")) {
            ps.setBoolean(1, active);
            ps.setString(2, userID);
            return ps.executeUpdate() > 0;
        }
    }
}
