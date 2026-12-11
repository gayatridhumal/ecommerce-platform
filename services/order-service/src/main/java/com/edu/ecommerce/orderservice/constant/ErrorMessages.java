
package com.edu.ecommerce.orderservice.constant;

/**
 * Central place for error messages and error titles returned by the API.
 *
 * <p>Messages ending in "REQUIRED" or "MUST" are used with Spring's {@code Assert}. Assert is a guard:
 * it checks that a value is valid, and if it is not, it stops the method at once with an exception.
 * This is called "fail fast".
 */
public final class ErrorMessages {

    public static final String TITLE_ORDER_NOT_FOUND = "Order not found";
    public static final String TITLE_PRODUCT_NOT_FOUND = "Product not found";
    public static final String TITLE_CATALOG_UNAVAILABLE = "Catalog unavailable";
    public static final String TITLE_VALIDATION_FAILED = "Validation failed";
    public static final String TITLE_INVALID_TOKEN = "Invalid token";
    public static final String TITLE_CONFLICT = "Conflict";

    public static final String ORDER_NOT_FOUND = "Order %s not found";
    public static final String PRODUCT_NOT_FOUND = "Product %s was not found in the catalog";
    public static final String CATALOG_UNAVAILABLE = "The catalog service is not available, please try again";
    public static final String DATA_CONFLICT = "The data conflicts with an existing record";
    public static final String CONCURRENT_UPDATE = "The order was changed by another request, please retry";

    public static final String TOKEN_MISSING = "Authentication token is missing";
    public static final String TOKEN_SUBJECT_MISSING = "Token does not contain a subject";
    public static final String TOKEN_EMAIL_MISSING = "Token does not contain an email";

    public static final String CUSTOMER_ID_REQUIRED = "Customer id must not be empty";
    public static final String CUSTOMER_EMAIL_REQUIRED = "Customer email must not be empty";
    public static final String PRODUCT_ID_REQUIRED = "Product id must not be empty";
    public static final String PRODUCT_NAME_REQUIRED = "Product name must not be empty";
    public static final String UNIT_PRICE_MUST_BE_POSITIVE = "Unit price must be greater than zero";
    public static final String QUANTITY_MUST_BE_POSITIVE = "Quantity must be greater than zero";
    public static final String ORDER_ID_REQUIRED = "Order id must not be empty";
    public static final String ORDER_REQUIRED = "Order must not be null";
    public static final String REQUEST_REQUIRED = "Request must not be null";
    public static final String ORDER_NOT_PENDING = "Order is not in PENDING state";
    public static final String REASON_REQUIRED = "Reason must not be empty";
    public static final String EVENT_ID_REQUIRED = "Event id must not be empty";
    public static final String AGGREGATE_ID_REQUIRED = "Aggregate id must not be empty";
    public static final String EVENT_TYPE_REQUIRED = "Event type must not be empty";
    public static final String TOPIC_REQUIRED = "Topic must not be empty";
    public static final String PAYLOAD_REQUIRED = "Payload must not be empty";

    public static final String ITEMS_REQUIRED = "At least one item is required";
    public static final String TOKEN_VALUE_REQUIRED = "Token must not be empty";
    public static final String EVENT_REQUIRED = "Event must not be null";
    public static final String EVENT_JSON_FAILED = "Could not convert the event to JSON";
    public static final String PAGE_REQUIRED = "Page must not be null";

    private ErrorMessages() {
    }
}