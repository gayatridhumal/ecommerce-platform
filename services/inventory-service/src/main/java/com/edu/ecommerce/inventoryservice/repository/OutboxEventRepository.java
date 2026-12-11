package com.edu.ecommerce.inventoryservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.ecommerce.inventoryservice.model.OutboxEvent;
import org.springframework.stereotype.Repository;

/**
 * Database access for {@link OutboxEvent}. Spring Data generates the implementation at startup.
 */
@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    /**
     * Finds the oldest events that were not sent to Kafka yet.
     *
     * @return up to 50 unpublished events, oldest first
     */
    List<OutboxEvent> findTop50ByPublishedAtIsNullOrderByIdAsc();
}