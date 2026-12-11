
package com.edu.ecommerce.orderservice.exception;

/**
 * Thrown when an ordered product does not exist in the catalog.
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of which product was not found
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
}