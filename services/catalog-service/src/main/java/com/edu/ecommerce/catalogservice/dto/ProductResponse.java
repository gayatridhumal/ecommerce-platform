package com.edu.ecommerce.catalogservice.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;
import com.edu.ecommerce.catalogservice.model.Product;

/**
 * Data returned to the client for one product.
 * It implements {@link Serializable} because it is stored in the Redis cache.
 *
 * @param id          database id
 * @param sku         stock keeping unit
 * @param name        product name
 * @param description description, may be null
 * @param price       price
 * @param categoryId  id of the category
 * @param attributes  extra details, never null
 * @param createdAt   time the product was created
 * @param updatedAt   time the product was last changed
 */
public record ProductResponse(
        String id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String categoryId,
        Map<String, String> attributes,
        Instant createdAt,
        Instant updatedAt) implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Converts an entity into a response.
     *
     * @param product the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the product is null
     */
    public static ProductResponse from(Product product) {
        Assert.notNull(product, ErrorMessages.PRODUCT_REQUIRED);
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategoryId(),
                new LinkedHashMap<>(product.getAttributes()),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}