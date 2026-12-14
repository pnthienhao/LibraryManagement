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
     * The order starts as PENDING. Everything runs in ONE transaction: if any
     * book is short, nothing is saved and the cart stays untouched. Prices come
     * from the database, never from the cart.
     *
     * @return the new order id
     */
    public int checkout(String userID, Cart cart, String deliveryMethod, String address) throws Exception {
        try ( Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                long total = 0;
                List<CartItem> lines = new ArrayList<>();
                for (CartItem ci : cart.getItems()) {
                    // take the stock and read the current price in one atomic statement
                    String sql = "UPDATE tblBooks SET stock = stock - ? OUTPUT inserted.price "
                            + "WHERE id = ? AND status = 1 AND stock >= ?";
                    try ( PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, ci.getQuantity());
                        ps.setInt(2, ci.getBookId());
                        ps.setInt(3, ci.getQuantity());
                        try ( ResultSet rs = ps.executeQuery()) {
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
                try ( PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO tblOrders(userID, total, deliveryMethod, address) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, userID);
                    ps.setLong(2, total);
                    ps.setString(3, deliveryMethod);
                    ps.setNString(4, address);
                    ps.executeUpdate();
                    try ( ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }
                try ( PreparedStatement ps = con.prepareStatement(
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

    /**
     * Allowed moves: PENDING to CONFIRMED or CANCELLED, CONFIRMED to COMPLETED
     * or CANCELLED. A member may only cancel their own PENDING order.
     * Cancelling puts the books back in stock. The order row is locked while we
     * check, so two clicks cannot restock twice.
     *
     * @return null on success, otherwise the reason it was refused
     */
    public String changeStatus(int orderId, String to, UserDto actor) throws Exception {
        try ( Connection con = DbUtils.getConnection()) {
            con.setAutoCommit(false);
            try {
                String current;
                String owner;
                try ( PreparedStatement ps = con.prepareStatement(
                        "SELECT status, userID FROM tblOrders WITH (UPDLOCK) WHERE id = ?")) {
                    ps.setInt(1, orderId);
                    try ( ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "Order not found.";
                        }
                        current = rs.getString(1).trim();
                        owner = rs.getString(2);
                    }
                }
                boolean allowed = ("PENDING".equals(current) && ("CONFIRMED".equals(to) || "CANCELLED".equals(to)))
                        || ("CONFIRMED".equals(current) && ("COMPLETED".equals(to) || "CANCELLED".equals(to)));
                if (!actor.isAdmin()) {
                    allowed = allowed && owner.equals(actor.getUserID()) && "PENDING".equals(current)
                            && "CANCELLED".equals(to);
                }
                if (!allowed) {
                    con.rollback();
                    return "This order cannot be changed from " + current + " to " + to + ".";
                }
                try ( PreparedStatement ps = con.prepareStatement("UPDATE tblOrders SET status = ? WHERE id = ?")) {
                    ps.setString(1, to);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }
                if ("CANCELLED".equals(to)) {
                    try ( PreparedStatement ps = con.prepareStatement(
                            "UPDATE b SET b.stock = b.stock + d.quantity FROM tblBooks b "
                            + "JOIN tblOrderDetails d ON d.bookId = b.id WHERE d.orderID = ?")) {
                        ps.setInt(1, orderId);
                        ps.executeUpdate();
                    }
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
     * userID == null -> every order (librarian). Newest first, each with its
     * lines.
     */
    public List<OrderDto> list(String userID) throws Exception {
        Map<Integer, OrderDto> orders = new LinkedHashMap<>();
        try ( Connection con = DbUtils.getConnection()) {
            String sql = "SELECT id, userID, orderDate, total, status, deliveryMethod, address FROM tblOrders "
                    + (userID == null ? "" : "WHERE userID = ? ") + "ORDER BY id DESC";
            try ( PreparedStatement ps = con.prepareStatement(sql)) {
                if (userID != null) {
                    ps.setString(1, userID);
                }
                try ( ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.put(rs.getInt(1), new OrderDto(rs.getInt(1), rs.getString(2), rs.getTimestamp(3),
                                rs.getLong(4), rs.getString(5).trim(), rs.getString(6).trim(), rs.getNString(7)));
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
            String sql2 = "SELECT d.orderID, d.bookId, b.title, a.name, d.price, d.quantity "
                    + "FROM tblOrderDetails d JOIN tblBooks b ON d.bookId = b.id JOIN tblAuthors a ON b.authorID = a.id "
                    + "WHERE d.orderID IN (" + ids + ")";
            try ( PreparedStatement ps = con.prepareStatement(sql2);  ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.get(rs.getInt(1)).getItems().add(new CartItem(rs.getInt(2), rs.getNString(3),
                            rs.getNString(4), rs.getInt(5), rs.getInt(6)));
                }
            }
        }
        return new ArrayList<>(orders.values());
    }
}
