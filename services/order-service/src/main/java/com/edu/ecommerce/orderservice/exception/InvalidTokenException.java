package com.edu.ecommerce.orderservice.exception;

/**
 * Thrown when a JWT is valid but misses information this service needs,
 * for example the subject or the email claim.
 */
public class InvalidTokenException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message explanation of what is missing in the token
     */
    public InvalidTokenException(String message) {
        super(message);
    }
}