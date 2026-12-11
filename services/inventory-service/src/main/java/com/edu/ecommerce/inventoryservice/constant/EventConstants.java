package com.edu.ecommerce.inventoryservice.constant;

/** Event type names written to the outbox and log texts of the event handling. */
public final class EventConstants {

    public static final String TYPE_INVENTORY_RESERVED = "InventoryReserved";
    public static final String TYPE_INVENTORY_REJECTED = "InventoryRejected";

    public static final String LOG_ORDER_CREATED_RECEIVED = "Received order.created for order {}";
    public static final String LOG_ALREADY_PROCESSED = "Event {} was already processed, skipping";
    public static final String LOG_STOCK_RESERVED = "Stock held for order {}";
    public static final String LOG_STOCK_REJECTED = "Stock rejected for order {}: {}";

    private EventConstants() {
    }
}