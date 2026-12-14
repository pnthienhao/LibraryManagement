package lms.model;

import java.io.Serializable;

/**
 * Error messages of the checkout form.
 */
public class OrderError implements Serializable {

    private String addressError = "";
    private String message = "";

    public OrderError() {
    }

    public String getAddressError() {
        return addressError;
    }

    public void setAddressError(String addressError) {
        this.addressError = addressError;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
