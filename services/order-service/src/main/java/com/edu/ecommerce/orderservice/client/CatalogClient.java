package com.edu.ecommerce.orderservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.edu.ecommerce.orderservice.constant.ErrorMessages;
import com.edu.ecommerce.orderservice.exception.CatalogUnavailableException;
import com.edu.ecommerce.orderservice.exception.ProductNotFoundException;

import java.util.Objects;

/**
 * Asks the catalog service for the name and the price of a product. The address is the service
 * name, which Eureka turns into a real address. The token of the customer is passed on, because
 * customers are allowed to read the catalog.
 */
@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(@LoadBalanced RestClient.Builder builder,
                         @Value("${catalog.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * Reads one product from the catalog.
     * Assert checks that the values are not null and not blank; if one is, it stops with an exception.
     *
     * @param productId   the catalog product id, must not be empty
     * @param bearerToken the token of the customer, without the word Bearer, must not be empty
     * @return the product
     * @throws ProductNotFoundException    if the catalog has no product with this id
     * @throws CatalogUnavailableException if the catalog cannot be reached or answers with an error
     * @throws IllegalArgumentException    if the id or the token is null or empty
     */
    public CatalogProduct getProduct(String productId, String bearerToken) {
        Assert.hasText(productId, ErrorMessages.PRODUCT_ID_REQUIRED);
        Assert.hasText(bearerToken, ErrorMessages.TOKEN_VALUE_REQUIRED);
        try {
            CatalogProduct product = restClient.get()
                    .uri("/api/v1/products/{id}", productId.trim())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .body(CatalogProduct.class);
            if (Objects.isNull(product)) {
                throw new CatalogUnavailableException(ErrorMessages.CATALOG_UNAVAILABLE);
            }
            return product;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(ErrorMessages.PRODUCT_NOT_FOUND.formatted(productId));
        } catch (RestClientException ex) {
            throw new CatalogUnavailableException(ErrorMessages.CATALOG_UNAVAILABLE);
        }
    }
}