package com.edu.ecommerce.inventoryservice.constant;

/** Names of the Kafka topics this service reads from and writes to. */
public final class KafkaTopics {

    /** Read: a new order was placed. */
    public static final String ORDER_CREATED = "order.created";
    /** Read: the order was paid and confirmed, so held stock becomes sold. */
    public static final String ORDER_CONFIRMED = "order.confirmed";
    /** Read: the order was cancelled, so held stock must be given back. */
    public static final String ORDER_CANCELLED = "order.cancelled";

    /** Written: the stock of an order is held. */
    public static final String INVENTORY_RESERVED = "inventory.reserved";
    /** Written: the stock of an order could not be held. */
    public static final String INVENTORY_REJECTED = "inventory.rejected";

    private KafkaTopics() {
    }
}