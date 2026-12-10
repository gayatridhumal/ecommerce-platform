package com.edu.ecommerce.inventoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * One product line of a reservation request.
 *
 * @param productId the product id from the catalog, required
 * @param quantity  how many items to hold, required, greater than zero
 */
public record ReservationItem(
        @NotBlank @Size(max = 64) String productId,
        @NotNull @Positive Integer quantity) {
}