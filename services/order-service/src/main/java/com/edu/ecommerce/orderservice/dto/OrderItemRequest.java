package com.edu.ecommerce.orderservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * One product line of an order request. The customer sends only the product and the quantity;
 * the name and the price always come from the catalog.
 *
 * @param productId the catalog product id, required
 * @param quantity  how many items, required, between 1 and 1000
 */
public record OrderItemRequest(
        @NotBlank @Size(max = 64) String productId,
        @NotNull @Positive @Max(1000) Integer quantity) {
}