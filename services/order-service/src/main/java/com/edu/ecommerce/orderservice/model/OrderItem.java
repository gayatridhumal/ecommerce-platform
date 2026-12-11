
package com.edu.ecommerce.orderservice.model;

import java.math.BigDecimal;

import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One product line of an order. The name and the price are copied from the catalog at the moment
 * of ordering, so a later price change does not change an old order.
 */
@Entity
@Table(name = "order_item")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    /** Required by JPA, not for application code. */
    protected OrderItem() {
    }

    /**
     * Creates an order line. Only the {@link Order} creates items, through {@code addItem}.
     * Assert checks that the values are valid; if one is not, it stops with an exception.
     *
     * @param order       the order this line belongs to, must not be null
     * @param productId   the catalog product id, must not be empty
     * @param productName the product name from the catalog, must not be empty
     * @param unitPrice   the price of one item, must be greater than zero
     * @param quantity    how many items, must be greater than zero
     * @throws IllegalArgumentException if a value is null, empty or not positive
     */
    OrderItem(Order order, String productId, String productName, BigDecimal unitPrice, int quantity) {
        Assert.notNull(order, ErrorMessages.ORDER_REQUIRED);
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        Assert.hasText(productName, ErrorMessages.PRODUCT_NAME_REQUIRED);
        Assert.isTrue(unitPrice != null && unitPrice.signum() > 0, ErrorMessages.UNIT_PRICE_MUST_BE_POSITIVE);
        Assert.isTrue(quantity > 0, ErrorMessages.QUANTITY_MUST_BE_POSITIVE);
        this.order = order;
        this.productId = productId.trim();
        this.productName = productName.trim();
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    /**
     * Returns the price of the whole line.
     *
     * @return unit price multiplied by the quantity
     */
    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}