package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lms.utils.DbUtils;

public class LoanDao {

    public static final int MAX_LOANS = 3;
    public static final int LOAN_DAYS = 14;
    public static final int RENEW_DAYS = 7;
    public static final int MAX_RENEWALS = 1;
    public static final int FINE_PER_DAY = 2000; // VND

    /**
     * userID == null -> every loan (librarian view). Open loans first, then by
     * due date.
     */
    public List<LoanDto> list(String userID) throws Exception {
        List<LoanDto> result = new ArrayList<>();
        String sql = "SELECT l.id, l.userID, b.title, l.borrowDate, l.dueDate, l.returnDate, l.renewCount, l.fine, l.finePaidDate "
                + "FROM tblLoans l JOIN tblBooks b ON l.bookId = b.id "
                + (userID == null ? "" : "WHERE l.userID = ? ")
                + "ORDER BY CASE WHEN l.returnDate IS NULL THEN 0 ELSE 1 END, l.dueDate";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            if (userID != null) {
                ps.setString(1, userID);
            }
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new LoanDto(rs.getInt(1), rs.getString(2), rs.getNString(3), rs.getDate(4),
                            rs.getDate(5), rs.getDate(6), rs.getInt(7), rs.getInt(8), rs.getDate(9)));
                }
            }
        }
        return result;
    }

    /**
     * bookId = 0 -> all active loans of the user.
     */
    private int countActive(Connection con, String userID, int bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tblLoans WHERE userID = ? AND returnDate IS NULL"
                + (bookId > 0 ? " AND bookId = ?" : "");
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            if (bookId > 0) {
                ps.setInt(2, bookId);
            }
            try ( ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * A member with an overdue book or an unpaid late fee may not borrow again.
     *
     * @return the reason, or null.
     */
    private String blockReason(Connection con, String userID) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM tblLoans WHERE userID = ? AND returnDate IS NULL "
                + "AND dueDate < CAST(GETDATE() AS DATE)), "
                + "(SELECT ISNULL(SUM(fine), 0) FROM tblLoans WHERE userID = ? AND returnDate IS NOT NULL "
                + "AND fine > 0 AND finePaidDate IS NULL)";
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userID);
            ps.setString(2, userID);
            try ( ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    return "You have an overdue book. Return it and pay any late fee before you borrow again.";
                }
                if (rs.getLong(2) > 0) {
                    return "You have an unpaid late fee of " + String.format(Locale.US, "%,d", rs.getLong(2))
                            + " ₫. Pay it in My loans before you borrow again.";
                }
            }
        }
        return null;
    }

    /**
     * @return null on success, otherwise the reason why the book could not be
     * borrowed.
     */
    public String borrow(String userID, int bookId) throws Exception {
        try ( Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                String reason = blockReason(con, userID);
                if (reason == null && countActive(con, userID, 0) >= MAX_LOANS) {
                    reason = "You can borrow at most " + MAX_LOANS + " books at a time.";
                } else if (reason == null && countActive(con, userID, bookId) > 0) {
                    reason = "You are already borrowing this book.";
                } else if (reason == null) {
                    // conditional decrement: two members can never take the last copy together
                    try ( PreparedStatement ps = con.prepareStatement(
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
                try ( PreparedStatement ps = con.prepareStatement(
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

    /**
     * Extends the due date once, only for the owner, only while the loan is
     * open and not overdue.
     */
    public boolean renew(int loanId, String userID) throws Exception {
        String sql = "UPDATE tblLoans SET dueDate = DATEADD(DAY, ?, dueDate), renewCount = renewCount + 1 "
                + "WHERE id = ? AND userID = ? AND returnDate IS NULL AND renewCount < ? "
                + "AND dueDate >= CAST(GETDATE() AS DATE) "
                + "AND NOT EXISTS (SELECT 1 FROM tblLoans f WHERE f.userID = ? AND f.returnDate IS NOT NULL "
                + "AND f.fine > 0 AND f.finePaidDate IS NULL)";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, RENEW_DAYS);
            ps.setInt(2, loanId);
            ps.setString(3, userID);
            ps.setInt(4, MAX_RENEWALS);
            ps.setString(5, userID);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marks a late fee as paid. owner == null (librarian, money taken at the
     * desk) may settle any fee; a member (paying online, simulated) only their
     * own.
     *
     * @return the amount that was settled, or -1 when there is nothing to pay
     * (no fee, already paid, or not theirs)
     */
    public int payFine(int loanId, String owner) throws Exception {
        String sql = "UPDATE tblLoans SET finePaidDate = CAST(GETDATE() AS DATE) OUTPUT inserted.fine "
                + "WHERE id = ? AND returnDate IS NOT NULL AND fine > 0 AND finePaidDate IS NULL"
                + (owner == null ? "" : " AND userID = ?");
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            if (owner != null) {
                ps.setString(2, owner);
            }
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /**
     * owner == null (librarian) may return any loan; a member only their own.
     *
     * @return the late fee in VND (0 if on time), or -1 when the loan was not
     * found or already returned
     */
    public int returnBook(int loanId, String owner) throws Exception {
        try ( Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                int fine;
                String sql = "UPDATE tblLoans SET returnDate = CAST(GETDATE() AS DATE), "
                        + "fine = CASE WHEN CAST(GETDATE() AS DATE) > dueDate "
                        + "THEN DATEDIFF(DAY, dueDate, CAST(GETDATE() AS DATE)) * ? ELSE 0 END "
                        + "OUTPUT inserted.fine WHERE id = ? AND returnDate IS NULL" + (owner == null ? "" : " AND userID = ?");
                try ( PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, FINE_PER_DAY);
                    ps.setInt(2, loanId);
                    if (owner != null) {
                        ps.setString(3, owner);
                    }
                    try ( ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                        fine = rs.getInt(1);
                    }
                }
                try ( PreparedStatement ps = con.prepareStatement(
                        "UPDATE tblBooks SET quantity = quantity + 1 WHERE id = (SELECT bookId FROM tblLoans WHERE id = ?)")) {
                    ps.setInt(1, loanId);
                    ps.executeUpdate();
                }
                con.commit();
                return fine;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }
}
