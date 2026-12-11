package com.edu.ecommerce.inventoryservice.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;
import com.edu.ecommerce.inventoryservice.constant.EventConstants;
import com.edu.ecommerce.inventoryservice.constant.KafkaTopics;
import com.edu.ecommerce.inventoryservice.dto.ReservationItem;
import com.edu.ecommerce.inventoryservice.dto.ReservationRequest;
import com.edu.ecommerce.inventoryservice.event.InventoryRejectedEvent;
import com.edu.ecommerce.inventoryservice.event.InventoryReservedEvent;
import com.edu.ecommerce.inventoryservice.event.OrderCreatedEvent;
import com.edu.ecommerce.inventoryservice.exception.InsufficientStockException;
import com.edu.ecommerce.inventoryservice.exception.StockNotFoundException;
import com.edu.ecommerce.inventoryservice.model.ProcessedEvent;
import com.edu.ecommerce.inventoryservice.repository.ProcessedEventRepository;

/**
 * Reacts to order events. For order.created it holds the stock and writes the result
 * (inventory.reserved or inventory.rejected) to the outbox.
 * It is not transactional itself: the stock is held in its own transaction, and the outbox row
 * with the processed marker is saved in a second, small transaction.
 */
@Service
public class OrderEventHandler {

    private static final Logger log = LoggerFactory.getLogger(OrderEventHandler.class);

    private final StockService stockService;
    private final OutboxService outboxService;
    private final ProcessedEventRepository processedEventRepository;
    private final TransactionTemplate transactionTemplate;

    public OrderEventHandler(StockService stockService,
                             OutboxService outboxService,
                             ProcessedEventRepository processedEventRepository,
                             PlatformTransactionManager transactionManager) {
        this.stockService = stockService;
        this.outboxService = outboxService;
        this.processedEventRepository = processedEventRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Holds the stock of a new order and records the outcome.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param event the order.created event, must not be null
     * @throws IllegalArgumentException if the event is incomplete
     */
    public void handleOrderCreated(OrderCreatedEvent event) {
        Assert.notNull(event, ErrorMessages.EVENT_REQUIRED);
        Assert.hasText(event.eventId(), ErrorMessages.EVENT_ID_REQUIRED);
        Assert.hasText(event.orderId(), ErrorMessages.ORDER_ID_REQUIRED);
        Assert.notEmpty(event.items(), ErrorMessages.ITEMS_REQUIRED);

        log.info(EventConstants.LOG_ORDER_CREATED_RECEIVED, event.orderId());

        // The same message may arrive twice; if we already handled it, do nothing.
        if (processedEventRepository.existsById(event.eventId())) {
            log.info(EventConstants.LOG_ALREADY_PROCESSED, event.eventId());
            return;
        }

        List<ReservationItem> items = event.items().stream()
                .map(item -> new ReservationItem(item.productId(), item.quantity()))
                .toList();

        try {
            stockService.reserve(new ReservationRequest(event.orderId(), items));
            log.info(EventConstants.LOG_STOCK_RESERVED, event.orderId());
            saveOutcome(event, EventConstants.TYPE_INVENTORY_RESERVED, KafkaTopics.INVENTORY_RESERVED,
                    new InventoryReservedEvent(UUID.randomUUID().toString(), event.orderId(),
                            event.customerId(), event.customerEmail(), event.totalAmount(), Instant.now()));
        } catch (StockNotFoundException | InsufficientStockException e) {
            // A business reason: the order cannot be served. Tell the order service.
            log.info(EventConstants.LOG_STOCK_REJECTED, event.orderId(), e.getMessage());
            saveOutcome(event, EventConstants.TYPE_INVENTORY_REJECTED, KafkaTopics.INVENTORY_REJECTED,
                    new InventoryRejectedEvent(UUID.randomUUID().toString(), event.orderId(),
                            event.customerEmail(), e.getMessage(), Instant.now()));
        }
    }

    /**
     * Saves the outbox row and the processed marker together, so both exist or neither does.
     */
    private void saveOutcome(OrderCreatedEvent source, String eventType, String topic, Object outcome) {
        transactionTemplate.executeWithoutResult(status -> {
            outboxService.record(source.orderId(), eventType, topic, outcome);
            processedEventRepository.save(new ProcessedEvent(source.eventId()));
        });
    }
}