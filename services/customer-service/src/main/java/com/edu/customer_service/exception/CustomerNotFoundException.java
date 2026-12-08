package com.edu.customer_service.exception;

/**
 * Thrown when a requested customer or profile does not exist.
 */
public class CustomerNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what was not found
     */
    public CustomerNotFoundException(String message) {
        super(message);
    }
}