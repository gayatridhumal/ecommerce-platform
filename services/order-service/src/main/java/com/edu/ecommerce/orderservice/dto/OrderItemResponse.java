
package com.edu.ecommerce.orderservice.dto;

import java.math.BigDecimal;

import org.springframework.util.Assert;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;
import com.edu.ecommerce.orderservice.model.OrderItem;

/**
 * Data returned to the client for one order line.
 *
 * @param productId   the catalog product id
 * @param productName the product name at the time of ordering
 * @param unitPrice   the price of one item at the time of ordering
 * @param quantity    how many items
 * @param lineTotal   unit price multiplied by the quantity
 */
public record OrderItemResponse(
        String productId,
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal) {

    /**
     * Converts an entity into a response.
     *
     * @param item the entity, must not be null
     * @return the response object
     * @throws IllegalArgumentException if the item is null
     */
    public static OrderItemResponse from(OrderItem item) {
        Assert.notNull(item, ErrorMessages.ORDER_REQUIRED);
        return new OrderItemResponse(
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal());
    }
}