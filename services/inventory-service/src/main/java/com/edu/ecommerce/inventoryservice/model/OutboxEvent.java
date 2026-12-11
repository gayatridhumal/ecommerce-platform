package com.edu.ecommerce.inventoryservice.model;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One event waiting to be sent to Kafka (the outbox pattern). It is saved in the same database
 * transaction as the change that caused it, so an event is never lost and never sent for a change
 * that was rolled back. A separate publisher sends the unpublished rows and sets {@code publishedAt}.
 */
@Entity
@Table(name = "outbox_event")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_id", nullable = false)
    private String aggregateId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "published_at")
    private Instant publishedAt;

    /** Required by JPA, not for application code. */
    protected OutboxEvent() {
    }

    /**
     * Creates an event that is not yet published.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param aggregateId the id of the order the event is about, must not be empty
     * @param eventType   the name of the event, for example OrderCreated, must not be empty
     * @param topic       the Kafka topic to send it to, must not be empty
     * @param payload     the event as JSON text, must not be empty
     * @throws IllegalArgumentException if a value is null or empty
     */
    public OutboxEvent(String aggregateId, String eventType, String topic, String payload) {
        Assert.hasText(aggregateId, ErrorMessages.AGGREGATE_ID_REQUIRED);
        Assert.hasText(eventType, ErrorMessages.EVENT_TYPE_REQUIRED);
        Assert.hasText(topic, ErrorMessages.TOPIC_REQUIRED);
        Assert.hasText(payload, ErrorMessages.PAYLOAD_REQUIRED);
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.topic = topic;
        this.payload = payload;
    }

    /**
     * Records that the event reached Kafka. Calling it again keeps the first time.
     */
    public void markPublished() {
        if (publishedAt == null) {
            publishedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getTopic() {
        return topic;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}