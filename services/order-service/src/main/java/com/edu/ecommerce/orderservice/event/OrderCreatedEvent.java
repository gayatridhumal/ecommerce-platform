package com.edu.ecommerce.orderservice.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;
import com.edu.ecommerce.orderservice.model.Order;

/**
 * The message sent to Kafka when a new order was saved. The inventory service reads it to hold the
 * stock, and later the payment and notification services read it too. It carries everything they
 * need, so they do not have to call the order service.
 *
 * @param eventId       unique id of this event, used to skip events that arrive twice
 * @param orderId       the order id, shared by every service in the saga
 * @param customerId    the Keycloak id of the customer
 * @param customerEmail the email address of the customer, for notifications
 * @param totalAmount   the total price of the order
 * @param items         the ordered products
 * @param occurredAt    time the event was created
 */
public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String customerId,
        String customerEmail,
        BigDecimal totalAmount,
        List<Item> items,
        Instant occurredAt) {

    /**
     * One product line of the order.
     *
     * @param productId   the catalog product id
     * @param productName the product name
     * @param quantity    how many items
     * @param unitPrice   the price of one item
     */
    public record Item(String productId, String productName, int quantity, BigDecimal unitPrice) {
    }

    /**
     * Builds the event from a saved order.
     *
     * @param order the order, must not be null
     * @return a new event with a fresh event id
     * @throws IllegalArgumentException if the order is null
     */
    public static OrderCreatedEvent from(Order order) {
        Assert.notNull(order, ErrorMessages.ORDER_REQUIRED);
        List<Item> lines = order.getItems().stream()
                .map(item -> new Item(item.getProductId(), item.getProductName(),
                        item.getQuantity(), item.getUnitPrice()))
                .toList();
        return new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.getId(),
                order.getCustomerId(),
                order.getCustomerEmail(),
                order.getTotalAmount(),
                lines,
                Instant.now());
    }
}