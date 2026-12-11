package com.edu.ecommerce.inventoryservice.constant;

/**
 * Names of the settings and log texts used by the outbox publisher.
 * The values of the settings are in order-service.properties in the config server.
 */
public final class OutboxConstants {

    /** Setting: pause in milliseconds between two publisher runs. */
    public static final String PROP_DELAY_MS = "outbox.publisher.delay-ms";

    /** Setting: seconds to wait for Kafka to confirm one message. */
    public static final String PROP_SEND_TIMEOUT_SECONDS = "outbox.publisher.send-timeout-seconds";

    /** Same settings written as Spring placeholders, because annotation values must be constants. */
    public static final String DELAY_MS_PLACEHOLDER = "${" + PROP_DELAY_MS + "}";
    public static final String SEND_TIMEOUT_PLACEHOLDER = "${" + PROP_SEND_TIMEOUT_SECONDS + "}";

    public static final String LOG_PUBLISHED = "Published {} for {} to {}";
    public static final String LOG_INTERRUPTED = "Outbox publishing interrupted";
    public static final String LOG_PUBLISH_FAILED = "Could not publish outbox event {}, will retry: {}";

    private OutboxConstants() {
    }
}