package com.edu.ecommerce.inventoryservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;
import com.edu.ecommerce.inventoryservice.model.OutboxEvent;
import com.edu.ecommerce.inventoryservice.repository.OutboxEventRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes events into the outbox table (the outbox pattern). It must be called inside the same
 * database transaction that changes the order, so the order and its event are saved together
 * or not at all. A separate publisher sends the saved events to Kafka.
 */
@Service
public class OutboxService {

    private final OutboxEventRepository repository;
    private final JsonMapper jsonMapper;

    public OutboxService(OutboxEventRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Saves an event in the outbox. {@code MANDATORY} means: if there is no running transaction,
     * this method refuses to run, so nobody can forget the transaction by mistake.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param aggregateId the id of the order the event is about, must not be empty
     * @param eventType   the name of the event, for example OrderCreated, must not be empty
     * @param topic       the Kafka topic to send it to, must not be empty
     * @param event       the event object, converted to JSON text, must not be null
     * @throws IllegalArgumentException if a value is null or empty
     * @throws IllegalStateException    if the event cannot be converted to JSON
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String aggregateId, String eventType, String topic, Object event) {
        Assert.notNull(event, ErrorMessages.EVENT_REQUIRED);
        String payload;
        try {
            payload = jsonMapper.writeValueAsString(event);
        } catch (JacksonException ex) {
            throw new IllegalStateException(ErrorMessages.EVENT_JSON_FAILED, ex);
        }
        repository.save(new OutboxEvent(aggregateId, eventType, topic, payload));
    }
}