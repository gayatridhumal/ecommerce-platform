package com.edu.ecommerce.inventoryservice.config;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.edu.ecommerce.inventoryservice.constant.OutboxConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edu.ecommerce.inventoryservice.model.OutboxEvent;
import com.edu.ecommerce.inventoryservice.repository.OutboxEventRepository;

/**
 * Sends the events saved in the outbox table to Kafka, oldest first.
 * An event is marked as published only after Kafka has confirmed it.
 * If Kafka is down, the event stays in the table and is sent on the next run.
 */
@Service
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final long sendTimeoutSeconds;

    public OutboxPublisher(OutboxEventRepository repository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           @Value(OutboxConstants.SEND_TIMEOUT_PLACEHOLDER) long sendTimeoutSeconds) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.sendTimeoutSeconds = sendTimeoutSeconds;
    }

    /**
     * Publishes up to 50 unpublished events. Stops at the first failure so that the order
     * of events for the same order id is never changed.
     */
    @Scheduled(fixedDelayString = OutboxConstants.DELAY_MS_PLACEHOLDER)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = repository.findTop50ByPublishedAtIsNullOrderByIdAsc();
        for (OutboxEvent event : pending) {
            try {
                // We wait for Kafka's confirmation; only then the event is marked as published.
                kafkaTemplate.send(event.getTopic(), event.getAggregateId(), event.getPayload())
                        .get(sendTimeoutSeconds, TimeUnit.SECONDS);
                event.markPublished();
                log.info(OutboxConstants.LOG_PUBLISHED, event.getEventType(), event.getAggregateId(), event.getTopic());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn(OutboxConstants.LOG_INTERRUPTED);
                return;
            } catch (Exception e) {
                log.warn(OutboxConstants.LOG_PUBLISH_FAILED, event.getId(), e.getMessage());
                return;
            }
        }
    }
}