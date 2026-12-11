package com.edu.ecommerce.orderservice.exception;

/**
 * Thrown when the catalog service cannot be reached or answers with an error.
 */
public class CatalogUnavailableException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of the problem
     */
    public CatalogUnavailableException(String message) {
        super(message);
    }
}