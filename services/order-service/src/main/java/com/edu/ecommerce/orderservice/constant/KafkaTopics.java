package com.edu.ecommerce.orderservice.constant;

/**
 * Names of the Kafka topics used by the order saga.
 *
 * <p>The order service writes order.created, order.confirmed and order.cancelled.
 * It reads inventory.rejected, payment.completed and payment.failed.
 */
public final class KafkaTopics {

    /** A new order was saved and now needs stock. */
    public static final String ORDER_CREATED = "order.created";

    /** The order was paid, so the held stock can be marked as sold. */
    public static final String ORDER_CONFIRMED = "order.confirmed";

    /** The order failed, so the held stock must be given back. */
    public static final String ORDER_CANCELLED = "order.cancelled";

    /** The inventory could not hold the stock. */
    public static final String INVENTORY_REJECTED = "inventory.rejected";

    /** The payment succeeded. */
    public static final String PAYMENT_COMPLETED = "payment.completed";

    /** The payment failed. */
    public static final String PAYMENT_FAILED = "payment.failed";

    private KafkaTopics() {
    }
}