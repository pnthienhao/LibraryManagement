package lms.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lms.utils.DbUtils;

public class OrderDao {

    /**
     * Payment is simulated (always succeeds), but stock and totals are real.
     * Everything runs in ONE transaction: if any book is short, nothing is saved and the cart stays untouched.
     * Prices come from the database, never from the cart.
     *
     * @return the new order id
     */
    public int checkout(String userID, Cart cart) throws Exception {
        try (Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                long total = 0;
                List<CartItem> lines = new ArrayList<>();
                for (CartItem ci : cart.getItems()) {
                    // take the stock and read the current price in one atomic statement
                    String sql = "UPDATE tblBooks SET stock = stock - ? OUTPUT inserted.price "
                            + "WHERE id = ? AND status = 1 AND stock >= ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, ci.getQuantity());
                        ps.setInt(2, ci.getBookId());
                        ps.setInt(3, ci.getQuantity());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new OrderException("Not enough stock for \"" + ci.getTitle()
                                        + "\". Please lower the quantity or remove it.");
                            }
                            int price = rs.getInt(1);
                            lines.add(new CartItem(ci.getBookId(), ci.getTitle(), ci.getAuthor(), price, ci.getQuantity()));
                            total += (long) price * ci.getQuantity();
                        }
                    }
                }
                int orderId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO tblOrders(userID, total) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, userID);
                    ps.setLong(2, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO tblOrderDetails(orderID, bookId, price, quantity) VALUES (?,?,?,?)")) {
                    for (CartItem line : lines) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, line.getBookId());
                        ps.setInt(3, line.getPrice());
                        ps.setInt(4, line.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                return orderId;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** userID == null -> every order (librarian). Newest first, each with its lines. */
    public List<OrderDto> list(String userID) throws Exception {
        Map<Integer, OrderDto> orders = new LinkedHashMap<>();
        try (Connection con = DbUtils.getConnection()) {
            String sql = "SELECT id, userID, orderDate, total FROM tblOrders "
                    + (userID == null ? "" : "WHERE userID = ? ") + "ORDER BY id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (userID != null) {
                    ps.setString(1, userID);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.put(rs.getInt(1), new OrderDto(rs.getInt(1), rs.getString(2), rs.getTimestamp(3), rs.getLong(4)));
                    }
                }
            }
            if (orders.isEmpty()) {
                return new ArrayList<>();
            }
            StringBuilder ids = new StringBuilder();
            for (Integer id : orders.keySet()) { // ints only, safe to concatenate
                ids.append(ids.length() == 0 ? "" : ",").append(id);
            }
            String sql2 = "SELECT d.orderID, d.bookId, b.title, b.author, d.price, d.quantity "
                    + "FROM tblOrderDetails d JOIN tblBooks b ON d.bookId = b.id WHERE d.orderID IN (" + ids + ")";
            try (PreparedStatement ps = con.prepareStatement(sql2); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.get(rs.getInt(1)).getItems().add(new CartItem(rs.getInt(2), rs.getNString(3),
                            rs.getNString(4), rs.getInt(5), rs.getInt(6)));
                }
            }
        }
        return new ArrayList<>(orders.values());
    }
}
