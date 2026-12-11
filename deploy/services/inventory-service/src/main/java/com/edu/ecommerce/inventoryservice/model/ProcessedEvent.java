package com.edu.ecommerce.inventoryservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on the @Scheduled methods, such as the outbox publisher. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}