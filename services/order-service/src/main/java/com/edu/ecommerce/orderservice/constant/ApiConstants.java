package com.edu.ecommerce.orderservice.constant;

/**
 * Path and paging constants used by the security rules and the paging code of the order service.
 * The paths of the endpoints themselves are written in the controller,
 * so if you change a path there, update ORDERS_BASE here too.
 */
public final class ApiConstants {

    /** Base path of every order endpoint. Keep it in sync with the controller. */
    public static final String ORDERS_BASE = "/api/v1/orders";

    /** Pattern matching every URL below the orders base path. */
    public static final String ORDERS_ALL_URLS = ORDERS_BASE + "/**";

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

    /** Default page number (first page) as text, because annotation values must be constants. */
    public static final String DEFAULT_PAGE = "0";

    /** Default page size as text. */
    public static final String DEFAULT_PAGE_SIZE = "20";

    /** Largest page size a client may ask for. Bigger values are reduced to this. */
    public static final int MAX_PAGE_SIZE = 100;

    private ApiConstants() {
    }
}