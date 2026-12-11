package com.edu.ecommerce.inventoryservice.model;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A record that an incoming event was already handled. Kafka can deliver the same message twice,
 * so before handling an event we check this table; if the id is here, the event is skipped
 * (an idempotent consumer).
 */
@Entity
@Table(name = "processed_event")
public class ProcessedEvent {

    @Id
    @Column(name = "event_id", length = 100)
    private String eventId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt = Instant.now();

    /** Required by JPA, not for application code. */
    protected ProcessedEvent() {
    }

    /**
     * Records an event as handled.
     * Assert checks that the id is not null and not blank; if it is, it stops with an exception.
     *
     * @param eventId the unique id of the event, must not be empty
     * @throws IllegalArgumentException if the id is null or empty
     */
    public ProcessedEvent(String eventId) {
        Assert.hasText(eventId, ErrorMessages.EVENT_ID_REQUIRED);
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}