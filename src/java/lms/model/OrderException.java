package lms.model;

/**
 * A business-rule failure at checkout (e.g. not enough stock). The message is
 * safe to show to the user.
 */
public class OrderException extends Exception {

    public OrderException(String message) {
        super(message);
    }
}
