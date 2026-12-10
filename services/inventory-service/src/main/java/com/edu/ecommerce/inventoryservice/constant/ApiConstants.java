package com.edu.ecommerce.inventoryservice.constant;

/**
 * Path constants used by the security rules of the inventory service.
 * The paths of the endpoints themselves are written in the controller,
 * so if you change a path there, update STOCK_BASE here too.
 */
public final class ApiConstants {

    /** Base path of every stock endpoint. */
    public static final String STOCK_BASE = "/api/v1/stock";

    /** Pattern matching every URL below the stock base path. */
    public static final String STOCK_ALL_URLS = STOCK_BASE + "/**";

    /** Public health endpoint (used by Docker and monitoring). */
    public static final String ACTUATOR_HEALTH = "/actuator/health";

    /** Public info endpoint. */
    public static final String ACTUATOR_INFO = "/actuator/info";

    /** URLs of the Swagger documentation, open without a token. */
    public static final String[] SWAGGER_URLS = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    private ApiConstants() {
    }
}