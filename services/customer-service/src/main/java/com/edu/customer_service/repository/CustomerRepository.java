package com.edu.customer_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.customer_service.model.Customer;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds the customer that belongs to a Keycloak user.
     *
     * @param keycloakId the Keycloak user id (token subject)
     * @return the customer, or an empty Optional if the user has no profile yet
     */
    Optional<Customer> findByKeycloakId(String keycloakId);
}