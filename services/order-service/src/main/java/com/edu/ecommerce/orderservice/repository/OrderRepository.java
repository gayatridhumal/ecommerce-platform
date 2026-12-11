package com.edu.ecommerce.orderservice.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.ecommerce.orderservice.model.Order;
import org.springframework.stereotype.Repository;

/**
 * Database access for {@link Order}. Spring Data generates the implementation at startup.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    /**
     * Finds the orders of one customer, one page at a time.
     *
     * @param customerId the Keycloak id of the customer
     * @param pageable   the page and sort request
     * @return one page of orders
     */
    Page<Order> findByCustomerId(String customerId, Pageable pageable);

    /**
     * Finds one order, but only if it belongs to the given customer. This stops a customer
     * from reading the orders of other people.
     *
     * @param id         the order id
     * @param customerId the Keycloak id of the customer
     * @return the order, or an empty Optional if it does not exist or belongs to someone else
     */
    Optional<Order> findByIdAndCustomerId(String id, String customerId);
}