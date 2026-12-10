package com.edu.ecommerce.inventoryservice.dto;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;
import com.edu.ecommerce.inventoryservice.model.ReservationStatus;
import com.edu.ecommerce.inventoryservice.model.StockReservation;

/**
 * Data returned to the client for one reservation line.
 *
 * @param orderId   the order that holds the stock
 * @param productId the product id
 * @param quantity  the held quantity
 * @param status    RESERVED, RELEASED or COMMITTED
 * @param createdAt time the reservation was made
 */
public record ReservationResponse(
        String orderId,
        String productId,
        int quantity,
        ReservationStatus status,
        Instant createdAt) {

    /**
     * Converts an entity into a response.
     *
     * @param reservation the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the reservation is null
     */
    public static ReservationResponse from(StockReservation reservation) {
        Assert.notNull(reservation, ErrorMessages.RESERVATION_REQUIRED);
        return new ReservationResponse(
                reservation.getOrderId(),
                reservation.getProductId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getCreatedAt());
    }
}