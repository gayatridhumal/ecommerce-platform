package com.edu.ecommerce.orderservice.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

/**
 * Two RestClient builders: a plain one for everything (including Eureka's own calls)
 * and a load balanced one that resolves service names like "catalog-service" through Eureka.
 */
@Configuration
public class RestClientConfig {

    /**
     * The default builder. Marked primary so that Eureka and other libraries get this one
     * and their calls to real host names are not sent through the load balancer.
     *
     * @return a plain RestClient builder
     */
    @Bean
    @Primary
    public RestClient.Builder plainRestClientBuilder() {
        return RestClient.builder();
    }

    /**
     * Builder that turns a service name (http://catalog-service) into a real address using Eureka.
     * Inject it with the @LoadBalanced qualifier.
     *
     * @return a load balanced RestClient builder
     */
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}