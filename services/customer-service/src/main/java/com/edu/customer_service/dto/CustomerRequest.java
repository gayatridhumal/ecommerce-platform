package com.edu.customer_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data a client sends to create or update a profile. Validated before the controller runs.
 *
 * @param firstName first name, required, at most 100 characters
 * @param lastName  last name, required, at most 100 characters
 * @param phone     phone number, optional, at most 30 characters
 */
public record CustomerRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 30) String phone) {
}