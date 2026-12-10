package com.edu.ecommerce.catalogservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.util.Assert;

import com.edu.ecommerce.catalogservice.constant.ErrorMessages;

/**
 * A product category stored in the MongoDB collection {@code categories}.
 */
@Document(collection = "categories")
public class Category {

    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    private String description;

    /** Required by Spring Data, not for application code. */
    protected Category() {
    }

    /**
     * Creates a new category.
     * Assert checks that the name is not null and not blank; if it is, it stops with an exception.
     *
     * @param name        the category name, must not be empty
     * @param description the description, may be null
     * @throws IllegalArgumentException if the name is null or empty
     */
    public Category(String name, String description) {
        Assert.hasText(name, ErrorMessages.NAME_REQUIRED);
        this.name = name.trim();
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}