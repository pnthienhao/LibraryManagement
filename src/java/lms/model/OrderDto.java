package lms.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderDto implements Serializable {

    private int id;
    private String userID;
    private Timestamp orderDate;
    private long total;
    private String status;         // PENDING, CONFIRMED, COMPLETED, CANCELLED
    private String deliveryMethod; // PICKUP, DELIVERY
    private String address;
    private List<CartItem> items = new ArrayList<>();

    public OrderDto() {
    }

    public OrderDto(int id, String userID, Timestamp orderDate, long total, String status,
            String deliveryMethod, String address) {
        this.id = id;
        this.userID = userID;
        this.orderDate = orderDate;
        this.total = total;
        this.status = status;
        this.deliveryMethod = deliveryMethod;
        this.address = address;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }
}
