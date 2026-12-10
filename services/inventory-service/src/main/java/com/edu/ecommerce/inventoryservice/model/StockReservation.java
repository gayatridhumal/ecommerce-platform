package com.edu.ecommerce.inventoryservice.model;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity mapped to the {@code stock_reservation} table. One object records that a given order
 * holds a given quantity of one product. The record lets us give the exact quantity back if the
 * order is cancelled.
 */
@Entity
@Table(name = "stock_reservation")
public class StockReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.RESERVED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /** Required by JPA, not for application code. */
    protected StockReservation() {
    }

    /**
     * Creates an active reservation.
     * Assert checks that the values are valid; if one is not, it stops with an exception.
     *
     * @param orderId   the order that holds the stock, must not be empty
     * @param productId the product id, must not be empty
     * @param quantity  the held quantity, must be greater than zero
     * @throws IllegalArgumentException if a value is empty or the quantity is not positive
     */
    public StockReservation(String orderId, String productId, int quantity) {
        Assert.hasText(orderId, ErrorMessages.ORDER_ID_REQUIRED);
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        Assert.isTrue(quantity > 0, ErrorMessages.QUANTITY_MUST_BE_POSITIVE);
        this.orderId = orderId.trim();
        this.productId = productId.trim();
        this.quantity = quantity;
    }

    /**
     * Marks the reservation as given back.
     *
     * @throws IllegalStateException if the reservation is not in the RESERVED state
     */
    public void markReleased() {
        Assert.state(status == ReservationStatus.RESERVED, ErrorMessages.RESERVATION_NOT_ACTIVE);
        this.status = ReservationStatus.RELEASED;
    }

    /**
     * Marks the reservation as sold.
     *
     * @throws IllegalStateException if the reservation is not in the RESERVED state
     */
    public void markCommitted() {
        Assert.state(status == ReservationStatus.RESERVED, ErrorMessages.RESERVATION_NOT_ACTIVE);
        this.status = ReservationStatus.COMMITTED;
    }

    public Long getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}