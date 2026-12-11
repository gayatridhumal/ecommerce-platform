package com.edu.ecommerce.orderservice.config;

import com.edu.ecommerce.orderservice.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.edu.ecommerce.orderservice.constant.ApiConstants;
import com.edu.ecommerce.orderservice.constant.SecurityConstants;

/**
 * Security rules of the order service: actuator and Swagger are open,
 * orders need a valid token from a CUSTOMER or an ADMIN.
 */
@Configuration
public class SecurityConfig {

    /**
     * @param http the Spring Security builder
     * @return the filter chain that validates the JWT on every request
     * @throws Exception if the chain cannot be built
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ApiConstants.ACTUATOR_HEALTH, ApiConstants.ACTUATOR_INFO).permitAll()
                        .requestMatchers(ApiConstants.SWAGGER_URLS).permitAll()
                        .requestMatchers(ApiConstants.ORDERS_ALL_URLS)
                        .hasAnyRole(SecurityConstants.CUSTOMER_ROLE, SecurityConstants.ADMIN_ROLE)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Turns the Keycloak realm roles in the token into Spring authorities (ROLE_ADMIN, ROLE_CUSTOMER).
     *
     * @return the converter used when the JWT is validated
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(JwtUtil::extractAuthorities);
        return converter;
    }
}