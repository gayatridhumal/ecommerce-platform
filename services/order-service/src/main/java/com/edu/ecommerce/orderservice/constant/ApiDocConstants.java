package com.edu.ecommerce.orderservice.constant;

/**
 * Texts shared by all Swagger/OpenAPI annotations of the order service.
 * Paths and the summary of each endpoint are written directly in the controller.
 */
public final class ApiDocConstants {

    public static final String TAG_ORDERS = "Orders";
    public static final String TAG_ORDERS_DESCRIPTION = "Place orders and read your own orders";
    public static final String SECURITY_SCHEME = "bearerAuth";

    public static final String HTTP_OK = "200";
    public static final String HTTP_CREATED = "201";
    public static final String HTTP_BAD_REQUEST = "400";
    public static final String HTTP_UNAUTHORIZED = "401";
    public static final String HTTP_NOT_FOUND = "404";
    public static final String HTTP_UNAVAILABLE = "503";

    public static final String RESPONSE_OK = "Success";
    public static final String RESPONSE_CREATED = "Order created, status PENDING";
    public static final String RESPONSE_BAD_REQUEST = "The request is not valid";
    public static final String RESPONSE_UNAUTHORIZED = "Missing or invalid token";
    public static final String RESPONSE_NOT_FOUND = "Order or product not found";
    public static final String RESPONSE_UNAVAILABLE = "Catalog service is not reachable";

    public static final String PARAM_ORDER_ID = "Id of the order";
    public static final String PARAM_PAGE = "Page number, starting at 0";
    public static final String PARAM_PAGE_SIZE = "Number of orders per page (maximum 100)";

    public static final String API_TITLE = "Order Service API";
    public static final String API_VERSION = "v1";
    public static final String API_DESCRIPTION = "Places orders and starts the order saga";

    public static final String SECURITY_SCHEME_TYPE = "bearer";
    public static final String SECURITY_BEARER_FORMAT = "JWT";
    private ApiDocConstants() {
    }
}