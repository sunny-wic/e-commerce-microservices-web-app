package edu.hm.dako.ecommerce;

/**
 * Custom exception to indicate that an order could not be canceled.
 */
public class OrderCancellationException extends RuntimeException {

    /**
     * Constructs a new OrderCancellationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public OrderCancellationException(String message, Throwable cause) {
        super(message, cause);
    }
}
