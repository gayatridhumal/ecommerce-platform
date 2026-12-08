package com.edu.customer_service.constant;

/**
 * Constants used for security: role names and JWT claim names issued by Keycloak.
 */
public final class SecurityConstants {

    /** Role name for administrators (without the Spring "ROLE_" prefix). */
    public static final String ADMIN_ROLE = "ADMIN";

    /** Role name for normal customers (without the Spring "ROLE_" prefix). */
    public static final String CUSTOMER_ROLE = "CUSTOMER";

    /** Prefix Spring Security adds in front of role names. */
    public static final String ROLE_PREFIX = "ROLE_";

    /** Keycloak claim that holds the realm level access information. */
    public static final String CLAIM_REALM_ACCESS = "realm_access";

    /** Key inside the realm access claim that holds the list of roles. */
    public static final String CLAIM_ROLES = "roles";

    /** Standard claim that holds the user's email address. */
    public static final String CLAIM_EMAIL = "email";

    private SecurityConstants() {
        // utility class, not meant to be instantiated
    }
}