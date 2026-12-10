package com.edu.ecommerce.inventoryservice.model;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * JPA entity mapped to the {@code stock} table. One object holds the stock of one product.
 *
 * <p>The {@code version} field gives optimistic locking: if two requests change the same row at the
 * same moment, the second save fails instead of silently overwriting the first.
 */
@Entity
@Table(name = "stock")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false, unique = true)
    private String productId;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Version
    private Long version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    /** Required by JPA, not for application code. */
    protected Stock() {
    }

    /**
     * Creates the stock record of a product.
     * Assert checks that the values are valid; if one is not, it stops with an exception.
     *
     * @param productId         the product id from the catalog, must not be empty
     * @param availableQuantity how many items can be sold, must not be negative
     * @throws IllegalArgumentException if the id is empty or the quantity is negative
     */
    public Stock(String productId, int availableQuantity) {
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        Assert.isTrue(availableQuantity >= 0, ErrorMessages.QUANTITY_MUST_NOT_BE_NEGATIVE);
        this.productId = productId.trim();
        this.availableQuantity = availableQuantity;
    }

    /**
     * Tells whether this many items can be reserved right now.
     *
     * @param quantity the wanted quantity
     * @return true if the quantity is positive and not more than the available stock
     */
    public boolean canReserve(int quantity) {
        return quantity > 0 && quantity <= availableQuantity;
    }

    /**
     * Sets the number of sellable items, for example after a delivery from the supplier.
     * Reserved items are not touched.
     *
     * @param quantity the new available quantity, must not be negative
     * @throws IllegalArgumentException if the quantity is negative
     */
    public void updateAvailableQuantity(int quantity) {
        Assert.isTrue(quantity >= 0, ErrorMessages.QUANTITY_MUST_NOT_BE_NEGATIVE);
        this.availableQuantity = quantity;
        touch();
    }

    /**
     * Holds items for an order: moves them from available to reserved.
     *
     * @param quantity how many items to hold, must be positive and not more than available
     * @throws IllegalArgumentException if the quantity is not positive
     * @throws IllegalStateException    if there is not enough available stock
     */
    public void reserve(int quantity) {
        Assert.isTrue(quantity > 0, ErrorMessages.QUANTITY_MUST_BE_POSITIVE);
        Assert.state(quantity <= availableQuantity, ErrorMessages.NOT_ENOUGH_AVAILABLE);
        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
        touch();
    }

    /**
     * Gives held items back: moves them from reserved to available again.
     *
     * @param quantity how many items to give back, must be positive and not more than reserved
     * @throws IllegalArgumentException if the quantity is not positive
     * @throws IllegalStateException    if fewer items are reserved
     */
    public void release(int quantity) {
        Assert.isTrue(quantity > 0, ErrorMessages.QUANTITY_MUST_BE_POSITIVE);
        Assert.state(quantity <= reservedQuantity, ErrorMessages.NOT_ENOUGH_RESERVED);
        this.reservedQuantity -= quantity;
        this.availableQuantity += quantity;
        touch();
    }

    /**
     * Marks held items as sold, after the payment: removes them from reserved.
     *
     * @param quantity how many items were sold, must be positive and not more than reserved
     * @throws IllegalArgumentException if the quantity is not positive
     * @throws IllegalStateException    if fewer items are reserved
     */
    public void commit(int quantity) {
        Assert.isTrue(quantity > 0, ErrorMessages.QUANTITY_MUST_BE_POSITIVE);
        Assert.state(quantity <= reservedQuantity, ErrorMessages.NOT_ENOUGH_RESERVED);
        this.reservedQuantity -= quantity;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}