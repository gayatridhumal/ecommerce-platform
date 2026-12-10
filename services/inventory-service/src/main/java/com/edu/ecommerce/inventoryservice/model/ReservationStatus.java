package com.edu.ecommerce.inventoryservice.model;

/**
 * The life cycle of one stock reservation.
 */
public enum ReservationStatus {

    /** Stock is held for an order that is not paid yet. */
    RESERVED,

    /** The order failed or was cancelled, so the stock was given back. */
    RELEASED,

    /** The order was paid, so the held stock is now sold. */
    COMMITTED
}