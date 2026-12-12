package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;

public class BookDao {

    private BookDto map(ResultSet rs) throws Exception {
        return new BookDto(rs.getInt("id"), rs.getNString("title"), rs.getNString("author"), rs.getNString("category"),
                rs.getInt("quantity"), rs.getInt("price"), rs.getInt("stock"), rs.getInt("status"));
    }

    private String where(String category) {
        return "WHERE status = 1 AND (title LIKE ? OR author LIKE ?)" + (category.isEmpty() ? "" : " AND category = ?");
    }

    /** Binds keyword (+ category) and returns the index of the next free parameter. */
    private int bind(PreparedStatement ps, String keyword, String category) throws SQLException {
        ps.setNString(1, "%" + keyword + "%");
        ps.setNString(2, "%" + keyword + "%");
        int next = 3;
        if (!category.isEmpty()) {
            ps.setNString(next++, category);
        }
        return next;
    }

    public int count(String keyword, String category) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM tblBooks " + where(category))) {
            bind(ps, keyword, category);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<BookDto> search(String keyword, String category, int page, int pageSize) throws Exception {
        List<BookDto> result = new ArrayList<>();
        String sql = "SELECT * FROM tblBooks " + where(category) + " ORDER BY id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            int next = bind(ps, keyword, category);
            ps.setInt(next, (page - 1) * pageSize);
            ps.setInt(next + 1, pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public BookDto getById(int id) throws Exception {
        try (Connection con = DbUtils.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM tblBooks WHERE id = ? AND status = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Same title + author already exists (ignoring the book being edited). */
    public boolean exists(String title, String author, int excludeId) throws Exception {
        String sql = "SELECT 1 FROM tblBooks WHERE status = 1 AND title = ? AND author = ? AND id <> ?";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, title);
            ps.setNString(2, author);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(BookDto b) throws Exception {
        String sql = "INSERT INTO tblBooks(title, author, category, quantity, price, stock, status) VALUES (?,?,?,?,?,?,1)";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, b.getTitle());
            ps.setNString(2, b.getAuthor());
            ps.setNString(3, b.getCategory());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getPrice());
            ps.setInt(6, b.getStock());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(BookDto b) throws Exception {
        String sql = "UPDATE tblBooks SET title = ?, author = ?, category = ?, quantity = ?, price = ?, stock = ? "
                + "WHERE id = ? AND status = 1";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, b.getTitle());
            ps.setNString(2, b.getAuthor());
            ps.setNString(3, b.getCategory());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getPrice());
            ps.setInt(6, b.getStock());
            ps.setInt(7, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Soft delete. Refused while someone still holds a copy. */
    public boolean remove(int id) throws Exception {
        String sql = "UPDATE tblBooks SET status = 0 WHERE id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM tblLoans WHERE bookId = ? AND returnDate IS NULL)";
        try (Connection con = DbUtils.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
