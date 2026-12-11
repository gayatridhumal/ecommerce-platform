package com.edu.ecommerce.orderservice.model;

/**
 * The life cycle of an order.
 */
public enum OrderStatus {

    /** The order is saved and waits for stock and payment. */
    PENDING,

    /** Stock was held and the payment succeeded. */
    CONFIRMED,

    /** Stock or payment failed, so the order was cancelled. */
    CANCELLED
}