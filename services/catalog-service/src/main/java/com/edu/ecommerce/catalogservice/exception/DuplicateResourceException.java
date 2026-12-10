package com.edu.ecommerce.catalogservice.exception;

/**
 * Thrown when something that must be unique, such as a SKU or a category name, already exists.
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what already exists
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}