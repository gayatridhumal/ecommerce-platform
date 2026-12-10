package com.edu.ecommerce.catalogservice.exception;

/**
 * Thrown when a requested category does not exist.
 */
public class CategoryNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what was not found
     */
    public CategoryNotFoundException(String message) {
        super(message);
    }
}