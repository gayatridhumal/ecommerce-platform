package com.edu.ecommerce.apigateway.constant;


public final class SecurityConstants {

    /** Role name for administrators (without the Spring "ROLE_" prefix). */
    public static final String ADMIN_ROLE = "ADMIN";

    /** Prefix Spring Security adds in front of role names. */
    public static final String ROLE_PREFIX = "ROLE_";

    /** Keycloak claim that holds the realm level access information. */
    public static final String CLAIM_REALM_ACCESS = "realm_access";

    /** Key inside the realm access claim that holds the list of roles. */
    public static final String CLAIM_ROLES = "roles";

    private SecurityConstants() {
    }
}