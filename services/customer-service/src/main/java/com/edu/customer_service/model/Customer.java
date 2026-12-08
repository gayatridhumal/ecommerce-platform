package com.edu.customer_service.model;

import java.time.Instant;

import org.springframework.util.Assert;
import com.edu.customer_service.constant.ErrorMessages;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity mapped to the {@code customer} table. One object represents one row.
 * The Keycloak id and the email come from the login token and can never be changed afterwards.
 */
@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "keycloak_id", nullable = false, unique = true)
    private String keycloakId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String phone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /** Required by JPA, not for application code. */
    protected Customer() {
    }

    /**
     * Creates a new customer linked to a Keycloak user.
     * Assert checks that each value is not null and not blank; if it is, it stops with an exception.
     *
     * @param keycloakId the Keycloak user id (token subject), must not be empty
     * @param email      the email address from the token, must not be empty
     * @throws IllegalArgumentException if one of the values is null or empty
     */
    public Customer(String keycloakId, String email) {
        Assert.hasText(keycloakId, ErrorMessages.KEYCLOAK_ID_REQUIRED);
        Assert.hasText(email, ErrorMessages.EMAIL_REQUIRED);
        this.keycloakId = keycloakId;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the first name.
     *
     * @param firstName the first name, must not be empty
     * @throws IllegalArgumentException if the value is null or empty
     */
    public void setFirstName(String firstName) {
        Assert.hasText(firstName, ErrorMessages.FIRST_NAME_REQUIRED);
        this.firstName = firstName;
    }

    /**
     * Sets the last name.
     *
     * @param lastName the last name, must not be empty
     * @throws IllegalArgumentException if the value is null or empty
     */
    public void setLastName(String lastName) {
        Assert.hasText(lastName, ErrorMessages.LAST_NAME_REQUIRED);
        this.lastName = lastName;
    }

    /**
     * Sets the phone number.
     *
     * @param phone the phone number, may be null because it is optional
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }
}