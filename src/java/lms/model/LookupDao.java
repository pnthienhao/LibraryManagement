package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;

/** One DAO for the two small lookup tables. Table and column names are constants, never user input. */
public class LookupDao {

    public static final LookupDao CATEGORIES = new LookupDao("tblCategories", "categoryID", 30);
    public static final LookupDao AUTHORS = new LookupDao("tblAuthors", "authorID", 50);

    private final String table;
    private final String bookColumn;
    private final int maxLength;

    private LookupDao(String table, String bookColumn, int maxLength) {
        this.table = table;
        this.bookColumn = bookColumn;
        this.maxLength = maxLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public List<LookupDto> list(boolean activeOnly) throws Exception {
        List<LookupDto> list = new ArrayList<>();
        String sql = "SELECT t.id, t.name, t.status, "
                + "(SELECT COUNT(*) FROM tblBooks b WHERE b." + bookColumn + " = t.id AND b.status = 1) "
                + "FROM " + table + " t " + (activeOnly ? "WHERE t.status = 1 " : "") + "ORDER BY t.name";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LookupDto(rs.getInt(1), rs.getNString(2), rs.getBoolean(3) ? 1 : 0, rs.getInt(4)));
            }
        }
        return list;
    }

    public boolean exists(String name, int excludeId) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT 1 FROM " + table + " WHERE name = ? AND id <> ?")) {
            ps.setNString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isActive(int id) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT 1 FROM " + table + " WHERE id = ? AND status = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(String name) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("INSERT INTO " + table + "(name) VALUES (?)")) {
            ps.setNString(1, name);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean rename(int id, String name) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE " + table + " SET name = ? WHERE id = ?")) {
            ps.setNString(1, name);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Disabling is refused while an active book still uses the item. */
    public boolean setActive(int id, boolean active) throws Exception {
        String sql = active ? "UPDATE " + table + " SET status = 1 WHERE id = ?"
                : "UPDATE " + table + " SET status = 0 WHERE id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM tblBooks WHERE status = 1 AND " + bookColumn + " = ?)";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (!active) {
                ps.setInt(2, id);
            }
            return ps.executeUpdate() > 0;
        }
    }
}
