package com.edu.ecommerce.inventoryservice.constant;

/**
 * Texts and codes used in the OpenAPI (Swagger) documentation.
 * Annotation values must be compile-time constants, so everything here is a static final String.
 */
public final class ApiDocConstants {

    public static final String API_TITLE = "Inventory Service API";
    public static final String API_VERSION = "v1";
    public static final String API_DESCRIPTION = "Stock levels and reservations. Everyone logged in can read stock; only administrators can change it.";

    /** Name of the security scheme shown on the Swagger Authorize button. */
    public static final String SECURITY_SCHEME = "bearerAuth";

    public static final String TAG_STOCK = "Stock";
    public static final String TAG_STOCK_DESCRIPTION = "Stock levels and order reservations";

    public static final String HTTP_OK = "200";
    public static final String HTTP_BAD_REQUEST = "400";
    public static final String HTTP_UNAUTHORIZED = "401";
    public static final String HTTP_FORBIDDEN = "403";
    public static final String HTTP_NOT_FOUND = "404";
    public static final String HTTP_CONFLICT = "409";

    public static final String RESPONSE_OK = "Request succeeded";
    public static final String RESPONSE_BAD_REQUEST = "Invalid request data";
    public static final String RESPONSE_UNAUTHORIZED = "Missing or invalid token";
    public static final String RESPONSE_FORBIDDEN = "Caller does not have the required role";
    public static final String RESPONSE_NOT_FOUND = "Product has no stock record";
    public static final String RESPONSE_CONFLICT = "Not enough stock, or the stock was changed at the same moment";

    public static final String PARAM_PRODUCT_ID = "Id of the product (from the catalog)";
    public static final String PARAM_ORDER_ID = "Id of the order";

    private ApiDocConstants() {
    }
}