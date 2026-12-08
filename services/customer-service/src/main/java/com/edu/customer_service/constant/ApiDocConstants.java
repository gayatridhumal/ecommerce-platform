package com.edu.customer_service.constant;


public final class ApiDocConstants {

    public static final String API_TITLE = "Customer Service API";
    public static final String API_VERSION = "v1";
    public static final String API_DESCRIPTION = "Manages customer profiles. Users are identified by their Keycloak token.";

    /** Name of the security scheme shown on the Swagger Authorize button. */
    public static final String SECURITY_SCHEME = "bearerAuth";

    public static final String TAG_NAME = "Customers";
    public static final String TAG_DESCRIPTION = "Customer profile operations";

    public static final String HTTP_OK = "200";
    public static final String HTTP_NO_CONTENT = "204";
    public static final String HTTP_BAD_REQUEST = "400";
    public static final String HTTP_UNAUTHORIZED = "401";
    public static final String HTTP_FORBIDDEN = "403";
    public static final String HTTP_NOT_FOUND = "404";

    public static final String RESPONSE_OK = "Request succeeded";
    public static final String RESPONSE_DELETED = "Customer deleted";
    public static final String RESPONSE_BAD_REQUEST = "Invalid request data";
    public static final String RESPONSE_UNAUTHORIZED = "Missing or invalid token";
    public static final String RESPONSE_FORBIDDEN = "Caller does not have the required role";
    public static final String RESPONSE_NOT_FOUND = "Customer or profile not found";

    public static final String PARAM_CUSTOMER_ID = "Database id of the customer";

    private ApiDocConstants() {
        // utility class, not meant to be instantiated
    }
}