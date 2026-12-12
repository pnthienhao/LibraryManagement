package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;

public class LoanDao {

    public static final int MAX_LOANS = 3;
    public static final int LOAN_DAYS = 14;

    /** userID == null -> every loan (librarian view). Active loans first, then by due date. */
    public List<LoanDto> list(String userID) throws Exception {
        List<LoanDto> result = new ArrayList<>();
        String sql = "SELECT l.id, l.userID, b.title, l.borrowDate, l.dueDate, l.returnDate "
                + "FROM tblLoans l JOIN tblBooks b ON l.bookId = b.id "
                + (userID == null ? "" : "WHERE l.userID = ? ")
                + "ORDER BY CASE WHEN l.returnDate IS NULL THEN 0 ELSE 1 END, l.dueDate";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (userID != null) {
                ps.setString(1, userID);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new LoanDto(rs.getInt(1), rs.getString(2), rs.getNString(3),
                            rs.getDate(4), rs.getDate(5), rs.getDate(6)));
                }
            }
        }
        return result;
    }

    /** bookId = 0 -> all active loans of the user. */
    private int countActive(Connection con, String userID, int bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tblLoans WHERE userID = ? AND returnDate IS NULL"
                + (bookId > 0 ? " AND bookId = ?" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            if (bookId > 0) {
                ps.setInt(2, bookId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** @return null on success, otherwise the reason why the book could not be borrowed. */
    public String borrow(String userID, int bookId) throws Exception {
        try (Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                String reason = null;
                if (countActive(con, userID, 0) >= MAX_LOANS) {
                    reason = "You can borrow at most " + MAX_LOANS + " books at a time.";
                } else if (countActive(con, userID, bookId) > 0) {
                    reason = "You are already borrowing this book.";
                } else {
                    // conditional decrement: two members can never take the last copy together
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE tblBooks SET quantity = quantity - 1 WHERE id = ? AND status = 1 AND quantity > 0")) {
                        ps.setInt(1, bookId);
                        if (ps.executeUpdate() == 0) {
                            reason = "This book is out of stock.";
                        }
                    }
                }
                if (reason != null) {
                    con.rollback();
                    return reason;
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO tblLoans(userID, bookId, dueDate) VALUES (?, ?, DATEADD(DAY, ?, CAST(GETDATE() AS DATE)))")) {
                    ps.setString(1, userID);
                    ps.setInt(2, bookId);
                    ps.setInt(3, LOAN_DAYS);
                    ps.executeUpdate();
                }
                con.commit();
                return null;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** owner == null (librarian) may return any loan; a member only their own. */
    public boolean returnBook(int loanId, String owner) throws Exception {
        try (Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "UPDATE tblLoans SET returnDate = CAST(GETDATE() AS DATE) WHERE id = ? AND returnDate IS NULL"
                        + (owner == null ? "" : " AND userID = ?");
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, loanId);
                    if (owner != null) {
                        ps.setString(2, owner);
                    }
                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE tblBooks SET quantity = quantity + 1 WHERE id = (SELECT bookId FROM tblLoans WHERE id = ?)")) {
                    ps.setInt(1, loanId);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }
}
