package com.edu.ecommerce.apigateway.constant;


public final class ApiConstants {

    /** Public health endpoint (used by Docker and monitoring). */
    public static final String ACTUATOR_HEALTH = "/actuator/health";

    /** Public info endpoint. */
    public static final String ACTUATOR_INFO = "/actuator/info";

    /** Pattern matching every URL below the customers base path. */
    public static final String CUSTOMERS_ALL_URLS = "/api/v1/customers/**";

    private ApiConstants() {
    }
}