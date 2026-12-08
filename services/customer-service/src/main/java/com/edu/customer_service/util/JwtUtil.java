package com.edu.customer_service.util;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;

import com.edu.customer_service.constant.ErrorMessages;
import com.edu.customer_service.constant.SecurityConstants;
import com.edu.customer_service.exception.InvalidTokenException;

/**
 * Helper methods to read information from a Keycloak JWT in a null-safe way.
 */
public final class JwtUtil {

    private JwtUtil() {
        // utility class, not meant to be instantiated
    }

    /**
     * Returns the subject (the unique Keycloak user id) of the token.
     *
     * @param jwt the decoded token, must not be null
     * @return the subject, never empty
     * @throws InvalidTokenException if the token or its subject is missing
     */
    public static String getSubject(Jwt jwt) {
        if (Objects.isNull(jwt)) {
            throw new InvalidTokenException(ErrorMessages.TOKEN_MISSING);
        }
        String subject = jwt.getSubject();
        if (!StringUtils.hasText(subject)) {
            throw new InvalidTokenException(ErrorMessages.TOKEN_SUBJECT_MISSING);
        }
        return subject;
    }

    /**
     * Returns the email claim of the token.
     *
     * @param jwt the decoded token, must not be null
     * @return the email address, never empty
     * @throws InvalidTokenException if the token or its email claim is missing
     */
    public static String getEmail(Jwt jwt) {
        if (Objects.isNull(jwt)) {
            throw new InvalidTokenException(ErrorMessages.TOKEN_MISSING);
        }
        String email = jwt.getClaimAsString(SecurityConstants.CLAIM_EMAIL);
        if (!StringUtils.hasText(email)) {
            throw new InvalidTokenException(ErrorMessages.TOKEN_EMAIL_MISSING);
        }
        return email;
    }

    /**
     * Converts the Keycloak realm roles of the token into Spring Security authorities.
     * Each role such as {@code ADMIN} becomes {@code ROLE_ADMIN}.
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