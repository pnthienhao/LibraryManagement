package lms.model;

import java.io.Serializable;

/**
 * Field errors of the book form + a general message (borrow/delete
 * failures...). Request attribute only.
 */
public class BookError implements Serializable {

    private String titleError = "";
    private String authorError = "";
    private String categoryError = "";
    private String quantityError = "";
    private String priceError = "";
    private String stockError = "";
    private String message = "";

    public BookError() {
    }

    public BookError(String message) {
        this.message = message;
    }

    public String getTitleError() {
        return titleError;
    }

    public void setTitleError(String titleError) {
        this.titleError = titleError;
    }

    public String getAuthorError() {
        return authorError;
    }

    public void setAuthorError(String authorError) {
        this.authorError = authorError;
    }

    public String getCategoryError() {
        return categoryError;
    }

    public void setCategoryError(String categoryError) {
        this.categoryError = categoryError;
    }

    public String getQuantityError() {
        return quantityError;
    }

    public void setQuantityError(String quantityError) {
        this.quantityError = quantityError;
    }

    public String getPriceError() {
        return priceError;
    }

    public void setPriceError(String priceError) {
        this.priceError = priceError;
    }

    public String getStockError() {
        return stockError;
    }

    public void setStockError(String stockError) {
        this.stockError = stockError;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
