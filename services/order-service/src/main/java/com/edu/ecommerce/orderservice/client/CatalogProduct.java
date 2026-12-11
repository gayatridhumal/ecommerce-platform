package com.edu.ecommerce.orderservice.client;

import java.math.BigDecimal;

/**
 * The part of a catalog product that the order service needs.
 *
 * @param id    the catalog product id
 * @param sku   the stock keeping unit
 * @param name  the product name
 * @param price the current price of one item
 */
public record CatalogProduct(String id, String sku, String name, BigDecimal price) {
}