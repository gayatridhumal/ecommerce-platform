package com.edu.ecommerce.inventoryservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.edu.ecommerce.inventoryservice.constant.ApiDocConstants;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Describes the API in general (title, version) and declares that it uses a Bearer JWT,
 * so Swagger UI shows an Authorize button.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the general OpenAPI description.
     *
     * @return the OpenAPI object used by springdoc
     */
    @Bean
    public OpenAPI inventoryServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(ApiDocConstants.API_TITLE)
                        .version(ApiDocConstants.API_VERSION)
                        .description(ApiDocConstants.API_DESCRIPTION))
                .components(new Components().addSecuritySchemes(
                        ApiDocConstants.SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}