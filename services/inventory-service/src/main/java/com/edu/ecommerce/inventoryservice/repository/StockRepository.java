package com.edu.ecommerce.inventoryservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.ecommerce.inventoryservice.model.Stock;
import org.springframework.stereotype.Repository;

/**
 * Database access for {@link Stock}. Spring Data generates the implementation at startup.
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    /**
     * Finds the stock record of a product.
     *
     * @param productId the product id from the catalog
     * @return the stock, or an empty Optional if the product has no stock record
     */
    Optional<Stock> findByProductId(String productId);
}