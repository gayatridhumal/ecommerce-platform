package com.edu.ecommerce.inventoryservice.constant;

/**
 * Central place for error messages and error titles returned by the API.
 *
 * <p>Messages ending in "REQUIRED" or "MUST" are used with Spring's {@code Assert}. Assert is a guard:
 * it checks that a value is valid, and if it is not, it stops the method at once with an exception.
 */
public final class ErrorMessages {

    public static final String TITLE_STOCK_NOT_FOUND = "Stock not found";
    public static final String TITLE_INSUFFICIENT_STOCK = "Not enough stock";
    public static final String TITLE_CONCURRENT_UPDATE = "Concurrent update";
    public static final String TITLE_CONFLICT = "Conflict";
    public static final String TITLE_VALIDATION_FAILED = "Validation failed";

    public static final String STOCK_NOT_FOUND_BY_PRODUCT = "No stock record for product %s";
    public static final String INSUFFICIENT_STOCK = "Not enough stock for product %s: requested %d, available %d";
    public static final String CONCURRENT_UPDATE = "The stock was changed by another request, please retry";
    public static final String DATA_CONFLICT = "The data conflicts with an existing record";

    public static final String PRODUCT_ID_REQUIRED = "Product id must not be empty";
    public static final String ORDER_ID_REQUIRED = "Order id must not be empty";
    public static final String QUANTITY_MUST_BE_POSITIVE = "Quantity must be greater than zero";
    public static final String QUANTITY_MUST_NOT_BE_NEGATIVE = "Quantity must not be negative";
    public static final String NOT_ENOUGH_AVAILABLE = "Not enough available stock";
    public static final String NOT_ENOUGH_RESERVED = "Not enough reserved stock";
    public static final String RESERVATION_NOT_ACTIVE = "Reservation is not in RESERVED state";
    public static final String REQUEST_REQUIRED = "Request must not be null";
    public static final String ITEMS_REQUIRED = "At least one item is required";
    public static final String STOCK_REQUIRED = "Stock must not be null";
    public static final String RESERVATION_REQUIRED = "Reservation must not be null";

    public static final String EVENT_ID_REQUIRED = "Event id must not be empty";
    public static final String AGGREGATE_ID_REQUIRED = "Aggregate id must not be empty";
    public static final String EVENT_TYPE_REQUIRED = "Event type must not be empty";
    public static final String TOPIC_REQUIRED = "Topic must not be empty";
    public static final String PAYLOAD_REQUIRED = "Payload must not be empty";
    public static final String EVENT_REQUIRED = "Event must not be null";
    public static final String EVENT_JSON_FAILED = "Could not convert the event to JSON";
    private ErrorMessages() {
    }
}