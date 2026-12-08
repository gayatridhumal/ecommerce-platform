package com.edu.customer_service.constant;

/**
 * Central place for all API path constants of the customer service.
 * Change a path here and every usage is updated automatically.
 */
public final class ApiConstants {

    /** Base path of every customer endpoint. */
    public static final String CUSTOMERS_BASE = "/api/v1/customers";

    /** Sub-path of the logged-in user's own profile. */
    public static final String PROFILE_PATH = "/profile";


    /** Full URL of the logged-in user's profile. */
    public static final String PROFILE_URL = CUSTOMERS_BASE + PROFILE_PATH;

    /** Pattern matching every URL below the customers base path. */
    public static final String CUSTOMERS_ALL_URLS = CUSTOMERS_BASE + "/**";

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
        // utility class, not meant to be instantiated
    }
}