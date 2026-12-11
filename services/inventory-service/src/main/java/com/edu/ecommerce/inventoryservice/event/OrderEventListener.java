package com.edu.ecommerce.inventoryservice.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.edu.ecommerce.inventoryservice.constant.KafkaTopics;
import com.edu.ecommerce.inventoryservice.service.OrderEventHandler;

import tools.jackson.databind.json.JsonMapper;

/** Reads order messages from Kafka and passes them to the handler. */
@Component
public class OrderEventListener {

    private final OrderEventHandler handler;
    private final JsonMapper jsonMapper;

    public OrderEventListener(OrderEventHandler handler, JsonMapper jsonMapper) {
        this.handler = handler;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Receives one order.created message (JSON text) and hands the event to the handler.
     *
     * @param message the JSON text sent by the order service
     */
    @KafkaListener(topics = KafkaTopics.ORDER_CREATED)
    public void onOrderCreated(String message) {
        handler.handleOrderCreated(jsonMapper.readValue(message, OrderCreatedEvent.class));
    }
}