package com.edu.ecommerce.catalogservice.constant;

/**
 * Names of the Redis caches used by the catalog service.
 */
public final class CacheConstants {

    /** Cache that holds single products, keyed by product id. */
    public static final String PRODUCT_CACHE = "products";

    private CacheConstants() {
     }
}