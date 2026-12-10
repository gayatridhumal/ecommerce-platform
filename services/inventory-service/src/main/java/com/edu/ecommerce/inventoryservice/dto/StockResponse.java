package com.edu.ecommerce.inventoryservice.dto;

import java.time.Instant;

import org.springframework.util.Assert;

import com.edu.ecommerce.inventoryservice.constant.ErrorMessages;
import com.edu.ecommerce.inventoryservice.model.Stock;

/**
 * Data returned to the client for the stock of one product.
 *
 * @param productId         the product id from the catalog
 * @param availableQuantity items that can still be sold
 * @param reservedQuantity  items held for orders that are not paid yet
 * @param updatedAt         time of the last change
 */
public record StockResponse(
        String productId,
        int availableQuantity,
        int reservedQuantity,
        Instant updatedAt) {

    /**
     * Converts an entity into a response.
     *
     * @param stock the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the stock is null
     */
    public static StockResponse from(Stock stock) {
        Assert.notNull(stock, ErrorMessages.STOCK_REQUIRED);
        return new StockResponse(
                stock.getProductId(),
                stock.getAvailableQuantity(),
                stock.getReservedQuantity(),
                stock.getUpdatedAt());
    }
}