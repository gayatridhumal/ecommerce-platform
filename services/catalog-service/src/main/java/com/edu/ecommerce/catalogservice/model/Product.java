package com.edu.ecommerce.catalogservice.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;

/**
 * A product stored in the MongoDB collection {@code products}. One object is one document.
 * The SKU is set once and never changes. The free-form {@code attributes} map holds details
 * that differ per product, for example RAM for a phone or size for a shirt.
 */
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    @Indexed(unique = true)
    private String sku;

    private String name;

    private String description;

    /** Stored as Decimal128 so that sorting and comparing prices works correctly in MongoDB. */
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal price;

    @Indexed
    private String categoryId;

    private Map<String, String> attributes = new HashMap<>();

    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();

    /** Required by Spring Data, not for application code. */
    protected Product() {
    }

    /**
     * Creates a new product.
     *
     * @param sku        the unique stock keeping unit, must not be empty
     * @param name       the product name, must not be empty
     * @param price      the price, must be greater than zero
     * @param categoryId the id of the category, must not be empty
     * @throws IllegalArgumentException if a value is null, empty or not positive
     */
    public Product(String sku, String name, BigDecimal price, String categoryId) {
        Assert.hasText(sku, ErrorMessages.SKU_REQUIRED);
        this.sku = sku.trim();
        applyDetails(name, null, price, categoryId, null);
    }

    /**
     * Replaces the changeable details of the product and refreshes the update time.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param name        the product name, must not be empty
     * @param description the description, may be null
     * @param price       the price, must be greater than zero
     * @param categoryId  the id of the category, must not be empty
     * @param attributes  extra details, may be null (then it becomes empty)
     * @throws IllegalArgumentException if a required value is null, empty or not positive
     */
    public void updateDetails(String name, String description, BigDecimal price,
                              String categoryId, Map<String, String> attributes) {
        applyDetails(name, description, price, categoryId, attributes);
    }

    private void applyDetails(String name, String description, BigDecimal price,
                              String categoryId, Map<String, String> attributes) {
        Assert.hasText(name, ErrorMessages.NAME_REQUIRED);
        Assert.notNull(price, ErrorMessages.PRICE_REQUIRED);
        Assert.isTrue(price.signum() > 0, ErrorMessages.PRICE_MUST_BE_POSITIVE);
        Assert.hasText(categoryId, ErrorMessages.CATEGORY_ID_REQUIRED);
        this.name = name.trim();
        this.description = description;
        this.price = price;
        this.categoryId = categoryId.trim();
        this.attributes = attributes == null ? new HashMap<>() : new HashMap<>(attributes);
        this.updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public Map<String, String> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}