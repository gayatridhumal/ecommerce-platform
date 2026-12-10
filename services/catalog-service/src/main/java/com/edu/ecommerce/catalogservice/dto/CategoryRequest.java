package com.edu.ecommerce.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data an administrator sends to create a category. Validated before the controller runs.
 *
 * @param name        category name, required, at most 100 characters
 * @param description description, optional, at most 500 characters
 */
public record CategoryRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description) {
}