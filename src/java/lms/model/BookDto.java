package lms.model;

import java.io.Serializable;

public class BookDto implements Serializable {

    private int id;
    private String title;
    private int authorId;
    private String author;
    private int categoryId;
    private String category;
    private int quantity; // copies to lend
    private int price;    // VND
    private int stock;    // copies to sell
    private int status;

    public BookDto() {
    }

    public BookDto(int id, String title, int authorId, String author, int categoryId, String category,
            int quantity, int price, int stock, int status) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.author = author;
        this.categoryId = categoryId;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.stock = stock;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
