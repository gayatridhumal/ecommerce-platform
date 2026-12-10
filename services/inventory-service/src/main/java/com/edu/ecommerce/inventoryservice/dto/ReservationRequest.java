package com.edu.ecommerce.inventoryservice.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data sent to hold stock for an order.
 *
 * @param orderId the id of the order that needs the stock, required
 * @param items   the products and quantities, at least one
 */
public record ReservationRequest(
        @NotBlank @Size(max = 64) String orderId,
        @NotEmpty List<@NotNull @Valid ReservationItem> items) {
}