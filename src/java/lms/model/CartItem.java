package lms.model;

import java.io.Serializable;

public class CartItem implements Serializable {

    private int bookId;
    private String title;
    private String author;
    private int price;
    private int quantity;
    private int available = -1; // copies in stock when the cart was last checked, -1 = not checked yet

    public CartItem() {
    }

    public CartItem(int bookId, String title, String author, int price, int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.price = price;
        this.quantity = quantity;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public long getSubtotal() {
        return (long) price * quantity;
    }
}
