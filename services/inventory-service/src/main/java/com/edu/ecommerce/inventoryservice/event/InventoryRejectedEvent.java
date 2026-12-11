package com.edu.ecommerce.inventoryservice.event;

import java.time.Instant;

/** Sent when the stock of an order could not be held. Order uses it to cancel the order. */
public record InventoryRejectedEvent(
        String eventId,
        String orderId,
        String customerEmail,
        String reason,
        Instant occurredAt) {
}