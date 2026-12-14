package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;

/**
 * Read-only queries for the librarian dashboard. Every SQL string here is a
 * constant.
 */
public class StatsDao {

    private static final String PAID = "status IN ('CONFIRMED','COMPLETED')";

    public long scalar(String sql) throws Exception {
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql);  ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    /**
     * Every column as text, ready to print in a table or feed a chart.
     */
    public List<String[]> rows(String sql) throws Exception {
        List<String[]> list = new ArrayList<>();
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql);  ResultSet rs = ps.executeQuery()) {
            int cols = ((ResultSetMetaData) rs.getMetaData()).getColumnCount();
            while (rs.next()) {
                String[] row = new String[cols];
                for (int i = 0; i < cols; i++) {
                    row[i] = rs.getString(i + 1);
                }
                list.add(row);
            }
        }
        return list;
    }

    public long books() throws Exception {
        return scalar("SELECT COUNT(*) FROM tblBooks WHERE status = 1");
    }

    public long members() throws Exception {
        return scalar("SELECT COUNT(*) FROM tblUsers WHERE roleID = 'MB' AND status = 1");
    }

    public long openLoans() throws Exception {
        return scalar("SELECT COUNT(*) FROM tblLoans WHERE returnDate IS NULL");
    }

    public long overdueLoans() throws Exception {
        return scalar("SELECT COUNT(*) FROM tblLoans WHERE returnDate IS NULL AND dueDate < CAST(GETDATE() AS DATE)");
    }

    public long pendingOrders() throws Exception {
        return scalar("SELECT COUNT(*) FROM tblOrders WHERE status = 'PENDING'");
    }

    /**
     * Late fees of returned loans that nobody has paid yet.
     */
    public long unpaidFines() throws Exception {
        return scalar("SELECT ISNULL(SUM(fine), 0) FROM tblLoans WHERE returnDate IS NOT NULL AND fine > 0 AND finePaidDate IS NULL");
    }

    public long revenueThisMonth() throws Exception {
        return scalar("SELECT ISNULL(SUM(total), 0) FROM tblOrders WHERE " + PAID
                + " AND orderDate >= DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1)");
    }

    /**
     * (yyyy-MM, revenue) for the last 6 months; months without orders are
     * missing.
     */
    public List<String[]> revenueByMonth() throws Exception {
        return rows("SELECT CONVERT(VARCHAR(7), orderDate, 120) AS m, SUM(total) FROM tblOrders WHERE " + PAID
                + " AND orderDate >= DATEADD(MONTH, -5, DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1)) "
                + "GROUP BY CONVERT(VARCHAR(7), orderDate, 120) ORDER BY m");
    }

    public List<String[]> topBorrowed() throws Exception {
        return rows("SELECT TOP 5 b.title, COUNT(*) FROM tblLoans l JOIN tblBooks b ON l.bookId = b.id "
                + "GROUP BY b.title ORDER BY COUNT(*) DESC, b.title");
    }

    /**
     * (member, title, due date, days late)
     */
    public List<String[]> overdueList() throws Exception {
        return rows("SELECT TOP 8 l.userID, b.title, CONVERT(VARCHAR(10), l.dueDate, 23), "
                + "DATEDIFF(DAY, l.dueDate, CAST(GETDATE() AS DATE)) FROM tblLoans l JOIN tblBooks b ON l.bookId = b.id "
                + "WHERE l.returnDate IS NULL AND l.dueDate < CAST(GETDATE() AS DATE) ORDER BY l.dueDate");
    }

    /**
     * (title, copies to sell, copies to lend) for books with 3 or fewer copies
     * left to sell
     */
    public List<String[]> lowStock() throws Exception {
        return rows("SELECT TOP 8 title, stock, quantity FROM tblBooks WHERE status = 1 AND stock <= 3 "
                + "ORDER BY stock, title");
    }
}
