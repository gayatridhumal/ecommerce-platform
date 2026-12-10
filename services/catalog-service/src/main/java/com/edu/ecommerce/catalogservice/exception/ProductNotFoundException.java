package com.edu.ecommerce.catalogservice.exception;

/**
 * Thrown when a requested product does not exist.
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what was not found
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
}