package com.edu.ecommerce.orderservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;
import com.edu.ecommerce.orderservice.model.Order;
import com.edu.ecommerce.orderservice.model.OrderStatus;

/**
 * Data returned to the client for one order. Build it inside a transaction,
 * because the order lines are loaded on demand.
 *
 * @param id            the order id
 * @param status        PENDING, CONFIRMED or CANCELLED
 * @param totalAmount   the total price
 * @param failureReason why the order was cancelled, null otherwise
 * @param createdAt     time the order was placed
 * @param updatedAt     time of the last change
 * @param items         the order lines
 */
public record OrderResponse(
        String id,
        OrderStatus status,
        BigDecimal totalAmount,
        String failureReason,
        Instant createdAt,
        Instant updatedAt,
        List<OrderItemResponse> items) {

    /**
     * Converts an entity into a response.
     *
     * @param order the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the order is null
     */
    public static OrderResponse from(Order order) {
        Assert.notNull(order, ErrorMessages.ORDER_REQUIRED);
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getFailureReason(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}