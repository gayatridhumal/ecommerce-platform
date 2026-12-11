package com.edu.ecommerce.orderservice.exception;

/**
 * Thrown when a requested order does not exist, or belongs to another customer.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what was not found
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
}