package com.edu.ecommerce.inventoryservice.event;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The part of the order.created event that inventory needs.
 * Other fields in the message are ignored, so order-service can add fields without breaking us.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String customerId,
        String customerEmail,
        BigDecimal totalAmount,
        List<Item> items) {

    /** One product line of the order. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(String productId, int quantity) {
    }
}