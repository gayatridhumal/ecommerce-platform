package com.edu.ecommerce.catalogservice.dto;

import java.math.BigDecimal;
import java.util.Map;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Data an administrator sends to create or update a product. Validated before the controller runs.
 * On update the SKU is ignored, because a SKU never changes after creation.
 *
 * @param sku         unique stock keeping unit, required, at most 50 characters
 * @param name        product name, required, at most 200 characters
 * @param description description, optional, at most 2000 characters
 * @param price       price, required, greater than zero, at most 2 decimals
 * @param categoryId  id of an existing category, required
 * @param attributes  extra details that differ per product, optional, at most 30 entries
 */
public record ProductRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 2000) String description,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotBlank String categoryId,
        @Size(max = 30) Map<String, String> attributes) {
}