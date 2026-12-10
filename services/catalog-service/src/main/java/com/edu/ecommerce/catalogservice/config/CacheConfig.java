package com.edu.ecommerce.catalogservice.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring's caching. The cache type (Redis), the lifetime of entries and the key prefix
 * come from the settings in the config server, so nothing else is needed here.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}