package com.edu.ecommerce.inventoryservice.exception;

/**
 * Thrown when a product has no stock record.
 */
public class StockNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what was not found
     */
    public StockNotFoundException(String message) {
        super(message);
    }
}