package com.edu.ecommerce.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.ecommerce.orderservice.model.ProcessedEvent;
import org.springframework.stereotype.Repository;

/**
 * Database access for {@link ProcessedEvent}. The built-in {@code existsById} tells whether
 * an event was already handled.
 */
@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {
}