package com.edu.ecommerce.inventoryservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.ecommerce.inventoryservice.model.StockReservation;
import org.springframework.stereotype.Repository;

/**
 * Database access for {@link StockReservation}. Spring Data generates the implementation at startup.
 */
@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    /**
     * Finds all reservations of one order.
     *
     * @param orderId the order id
     * @return the reservations, empty if the order holds no stock
     */
    List<StockReservation> findByOrderId(String orderId);

    /**
     * Finds the reservation of one product within one order.
     *
     * @param orderId   the order id
     * @param productId the product id
     * @return the reservation, or an empty Optional if there is none
     */
    Optional<StockReservation> findByOrderIdAndProductId(String orderId, String productId);
}