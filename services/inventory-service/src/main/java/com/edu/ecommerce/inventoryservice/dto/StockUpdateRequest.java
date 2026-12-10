package com.edu.ecommerce.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Data an administrator sends to set the sellable quantity of a product.
 *
 * @param availableQuantity how many items can be sold, required, zero or more
 */
public record StockUpdateRequest(
        @NotNull @PositiveOrZero Integer availableQuantity) {
}