package com.edu.ecommerce.inventoryservice.exception;

/**
 * Thrown when an order asks for more items than are available.
 */
public class InsufficientStockException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation with the product, the requested and the available quantity
     */
    public InsufficientStockException(String message) {
        super(message);
    }
}