package com.edu.ecommerce.catalogservice.dto;

import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;
import com.edu.ecommerce.catalogservice.model.Category;

/**
 * Data returned to the client for one category.
 *
 * @param id          database id
 * @param name        category name
 * @param description description, may be null
 */
public record CategoryResponse(String id, String name, String description) {

    /**
     * Converts an entity into a response.
     *
     * @param category the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the category is null
     */
    public static CategoryResponse from(Category category) {
        Assert.notNull(category, ErrorMessages.CATEGORY_REQUIRED);
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}