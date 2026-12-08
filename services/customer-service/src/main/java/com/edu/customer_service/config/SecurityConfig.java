package com.edu.customer_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import com.edu.customer_service.constant.ApiConstants;
import com.edu.customer_service.constant.SecurityConstants;
import com.edu.customer_service.util.JwtUtil;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Defines who may call which URL. Rules are checked from top to bottom.
     *
     * @param http the Spring Security builder
     * @return the configured filter chain
     * @throws Exception if the configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ApiConstants.ACTUATOR_HEALTH, ApiConstants.ACTUATOR_INFO).permitAll()
                        .requestMatchers(ApiConstants.SWAGGER_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, ApiConstants.PROFILE_URL)
                        .hasAnyRole(SecurityConstants.CUSTOMER_ROLE, SecurityConstants.ADMIN_ROLE)
                        .requestMatchers(HttpMethod.PUT, ApiConstants.PROFILE_URL)
                        .hasAnyRole(SecurityConstants.CUSTOMER_ROLE, SecurityConstants.ADMIN_ROLE)
                        .requestMatchers(ApiConstants.CUSTOMERS_BASE, ApiConstants.CUSTOMERS_ALL_URLS)
                        .hasRole(SecurityConstants.ADMIN_ROLE)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    /**
     * Builds the converter that turns Keycloak realm roles into Spring authorities.
     *
     * @return the converter
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(JwtUtil::extractAuthorities);
        return converter;
    }
}