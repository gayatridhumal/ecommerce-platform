package com.edu.ecommerce.orderservice.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * JPA entity mapped to the {@code orders} table. One object is one order with its lines.
 *
 * <p>The id is a UUID created here, so every service in the saga can use the same order id.
 * The {@code version} field gives optimistic locking: if two events try to change the same order
 * at the same moment, the second save fails instead of overwriting the first.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "failure_reason")
    private String failureReason;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    /** Required by JPA, not for application code. */
    protected Order() {
    }

    /**
     * Creates a new order in the PENDING state with a fresh UUID.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param customerId    the Keycloak id of the customer, must not be empty
     * @param customerEmail the email of the customer, must not be empty
     * @throws IllegalArgumentException if a value is null or empty
     */
    public Order(String customerId, String customerEmail) {
        Assert.hasText(customerId, ErrorMessages.CUSTOMER_ID_REQUIRED);
        Assert.hasText(customerEmail, ErrorMessages.CUSTOMER_EMAIL_REQUIRED);
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId.trim();
        this.customerEmail = customerEmail.trim();
    }

    /**
     * Adds a product line and adds its price to the total of the order.
     *
     * @param productId   the catalog product id, must not be empty
     * @param productName the product name, must not be empty
     * @param unitPrice   the price of one item, must be greater than zero
     * @param quantity    how many items, must be greater than zero
     * @throws IllegalArgumentException if a value is null, empty or not positive
     */
    public void addItem(String productId, String productName, BigDecimal unitPrice, int quantity) {
        OrderItem item = new OrderItem(this, productId, productName, unitPrice, quantity);
        items.add(item);
        totalAmount = totalAmount.add(item.getLineTotal());
        touch();
    }

    /**
     * Marks the order as confirmed, after stock was held and the payment succeeded.
     *
     * @throws IllegalStateException if the order is not PENDING
     */
    public void confirm() {
        Assert.state(status == OrderStatus.PENDING, ErrorMessages.ORDER_NOT_PENDING);
        this.status = OrderStatus.CONFIRMED;
        touch();
    }

    /**
     * Marks the order as cancelled, for example after a failed payment.
     * Assert checks that the reason is not empty; if it is, it stops with an exception.
     *
     * @param reason why the order was cancelled, must not be empty
     * @throws IllegalArgumentException if the reason is null or empty
     * @throws IllegalStateException    if the order is not PENDING
     */
    public void cancel(String reason) {
        Assert.hasText(reason, ErrorMessages.REASON_REQUIRED);
        Assert.state(status == OrderStatus.PENDING, ErrorMessages.ORDER_NOT_PENDING);
        this.status = OrderStatus.CANCELLED;
        this.failureReason = reason.length() > 255 ? reason.substring(0, 255) : reason;
        touch();
    }

    /**
     * Tells whether the order still waits for the result of the saga.
     *
     * @return true if the status is PENDING
     */
    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}