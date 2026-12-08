package com.edu.customer_service.constant;

/**
 * Central place for error messages and error titles returned by the API.
 */
public final class ErrorMessages {

    public static final String TITLE_CUSTOMER_NOT_FOUND = "Customer not found";
    public static final String TITLE_VALIDATION_FAILED = "Validation failed";
    public static final String TITLE_INVALID_TOKEN = "Invalid token";

    public static final String PROFILE_NOT_FOUND = "No profile found for this user";
    public static final String CUSTOMER_NOT_FOUND_BY_ID = "Customer %d not found";

    public static final String TOKEN_MISSING = "Authentication token is missing";
    public static final String TOKEN_SUBJECT_MISSING = "Token does not contain a subject";
    public static final String TOKEN_EMAIL_MISSING = "Token does not contain an email";

    public static final String KEYCLOAK_ID_REQUIRED = "Keycloak id must not be empty";
    public static final String EMAIL_REQUIRED = "Email must not be empty";
    public static final String FIRST_NAME_REQUIRED = "First name must not be empty";
    public static final String LAST_NAME_REQUIRED = "Last name must not be empty";
    public static final String REQUEST_REQUIRED = "Request must not be null";
    public static final String CUSTOMER_ID_REQUIRED = "Customer id must not be null";
    public static final String CUSTOMER_REQUIRED = "Customer must not be null";

    private ErrorMessages() {
        // utility class, not meant to be instantiated
    }
}