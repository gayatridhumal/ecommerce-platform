package com.edu.ecommerce.orderservice.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data a customer sends to place an order.
 *
 * @param items the products and quantities, at least one and at most 50
 */
public record CreateOrderRequest(
        @NotEmpty @Size(max = 50) List<@NotNull @Valid OrderItemRequest> items) {
}