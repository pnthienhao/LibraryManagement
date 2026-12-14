package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lms.utils.DbUtils;

public class BookDao {

    private static final String COLUMNS = "SELECT b.id, b.title, b.authorID, a.name AS author, b.categoryID, "
            + "c.name AS category, b.quantity, b.price, b.stock, b.status ";
    private static final String FROM = "FROM tblBooks b JOIN tblAuthors a ON b.authorID = a.id "
            + "JOIN tblCategories c ON b.categoryID = c.id ";

    private BookDto map(ResultSet rs) throws Exception {
        return new BookDto(rs.getInt("id"), rs.getNString("title"), rs.getInt("authorID"), rs.getNString("author"),
                rs.getInt("categoryID"), rs.getNString("category"), rs.getInt("quantity"), rs.getInt("price"),
                rs.getInt("stock"), rs.getBoolean("status") ? 1 : 0);
    }

    private String where(BookFilter f) {
        StringBuilder w = new StringBuilder("WHERE b.status = 1 AND (b.title LIKE ? OR a.name LIKE ?)");
        if (f.getCat() > 0) {
            w.append(" AND b.categoryID = ?");
        }
        if (f.getMinPrice() >= 0) {
            w.append(" AND b.price >= ?");
        }
        if (f.getMaxPrice() >= 0) {
            w.append(" AND b.price <= ?");
        }
        if ("borrow".equals(f.getAvail())) {
            w.append(" AND b.quantity > 0");
        } else if ("buy".equals(f.getAvail())) {
            w.append(" AND b.stock > 0");
        }
        return w.toString() + " ";
    }

    /**
     * A typed % or _ is searched as a normal character, not as a wildcard.
     */
    private static String like(String keyword) {
        return "%" + keyword.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
    }

    /**
     * Binds the filter and returns the index of the next free parameter.
     */
    private int bind(PreparedStatement ps, BookFilter f) throws SQLException {
        int i = 1;
        ps.setNString(i++, like(f.getKw()));
        ps.setNString(i++, like(f.getKw()));
        if (f.getCat() > 0) {
            ps.setInt(i++, f.getCat());
        }
        if (f.getMinPrice() >= 0) {
            ps.setInt(i++, f.getMinPrice());
        }
        if (f.getMaxPrice() >= 0) {
            ps.setInt(i++, f.getMaxPrice());
        }
        return i;
    }

    /**
     * Whitelist: the sort key from the request is never put into SQL directly.
     */
    private String orderBy(String sort) {
        switch (sort) {
            case "priceAsc":
                return "b.price ASC, b.id DESC";
            case "priceDesc":
                return "b.price DESC, b.id DESC";
            case "titleAsc":
                return "b.title ASC";
            case "titleDesc":
                return "b.title DESC";
            default:
                return "b.id DESC";
        }
    }

    public int count(BookFilter f) throws Exception {
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) " + FROM + where(f))) {
            bind(ps, f);
            try ( ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<BookDto> search(BookFilter f) throws Exception {
        List<BookDto> result = new ArrayList<>();
        String sql = COLUMNS + FROM + where(f) + "ORDER BY " + orderBy(f.getSort()) + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            int next = bind(ps, f);
            ps.setInt(next, (f.getPage() - 1) * BookFilter.PAGE_SIZE);
            ps.setInt(next + 1, BookFilter.PAGE_SIZE);
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public BookDto getById(int id) throws Exception {
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(COLUMNS + FROM + "WHERE b.id = ? AND b.status = 1")) {
            ps.setInt(1, id);
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Same title + author already exists (ignoring the book being edited).
     */
    public boolean exists(String title, int authorId, int excludeId) throws Exception {
        String sql = "SELECT 1 FROM tblBooks WHERE status = 1 AND title = ? AND authorID = ? AND id <> ?";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, title);
            ps.setInt(2, authorId);
            ps.setInt(3, excludeId);
            try ( ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(BookDto b) throws Exception {
        String sql = "INSERT INTO tblBooks(title, authorID, categoryID, quantity, price, stock, status) VALUES (?,?,?,?,?,?,1)";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, b.getTitle());
            ps.setInt(2, b.getAuthorId());
            ps.setInt(3, b.getCategoryId());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getPrice());
            ps.setInt(6, b.getStock());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(BookDto b) throws Exception {
        String sql = "UPDATE tblBooks SET title = ?, authorID = ?, categoryID = ?, quantity = ?, price = ?, stock = ? "
                + "WHERE id = ? AND status = 1";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setNString(1, b.getTitle());
            ps.setInt(2, b.getAuthorId());
            ps.setInt(3, b.getCategoryId());
            ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getPrice());
            ps.setInt(6, b.getStock());
            ps.setInt(7, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Soft delete. Refused while someone still holds a copy.
     */
    public boolean remove(int id) throws Exception {
        String sql = "UPDATE tblBooks SET status = 0 WHERE id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM tblLoans WHERE bookId = ? AND returnDate IS NULL)";
        try ( Connection con = DbUtils.getConnection();  PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
