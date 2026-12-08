package com.edu.customer_service.dto;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.customer_service.constant.ErrorMessages;
import com.edu.customer_service.model.Customer;

/**
 * Data returned to the client. The internal Keycloak id is intentionally not included.
 *
 * @param id        database id
 * @param email     email address
 * @param firstName first name
 * @param lastName  last name
 * @param phone     phone number, may be null
 * @param createdAt time the profile was created
 */
public record CustomerResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        Instant createdAt) {

    /**
     * Converts an entity into a response.
     *
     * @param customer the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the customer is null
     */
    public static CustomerResponse from(Customer customer) {
        Assert.notNull(customer, ErrorMessages.CUSTOMER_REQUIRED);
        return new CustomerResponse(
                customer.getId(),
                customer.getEmail(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhone(),
                customer.getCreatedAt());
    }
}