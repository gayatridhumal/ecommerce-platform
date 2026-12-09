package com.edu.ecommerce.apigateway.util;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;

import com.edu.ecommerce.apigateway.constant.SecurityConstants;

/**
 * Helper methods to read information from a Keycloak JWT in a null-safe way.
 */
public final class JwtUtil {

    private JwtUtil() {
        // utility class, not meant to be instantiated
    }

    /**
     * Converts the Keycloak realm roles of the token into Spring Security authorities.
     * Each role such as {@code ADMIN} becomes {@code ROLE_ADMIN}.
     * Null, missing or blank values are skipped, so a token without roles gives an empty list.
     *
     * @param jwt the decoded token, may be null
     * @return the authorities, or an empty list if the token has no roles
     */
    public static List<GrantedAuthority> extractAuthorities(Jwt jwt) {
        if (Objects.isNull(jwt)) {
            return List.of();
        }
        Map<String, Object> realmAccess = jwt.getClaim(SecurityConstants.CLAIM_REALM_ACCESS);
        if (Objects.isNull(realmAccess)) {
            return List.of();
        }
        Object roles = realmAccess.get(SecurityConstants.CLAIM_ROLES);
        if (!(roles instanceof Collection<?> roleCollection)) {
            return List.of();
        }
        return roleCollection.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(StringUtils::hasText)
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + role))
                .toList();
    }
}