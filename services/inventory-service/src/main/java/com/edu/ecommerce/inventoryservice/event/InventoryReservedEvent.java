package com.edu.ecommerce.inventoryservice.event;

import java.math.BigDecimal;
import java.time.Instant;

/** Sent when the stock of an order is held. Payment uses it to charge the customer. */
public record InventoryReservedEvent(
        String eventId,
        String orderId,
        String customerId,
        String customerEmail,
        BigDecimal totalAmount,
        Instant occurredAt) {
}