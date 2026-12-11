package com.edu.ecommerce.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.edu.ecommerce.orderservice.constant.ApiDocConstants;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Describes the order API in Swagger UI and adds the "Authorize" button for the JWT. */
@Configuration
public class OpenApiConfig {

    /**
     * @return the OpenAPI description with a bearer-token security scheme
     */
    @Bean
    public OpenAPI orderServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(ApiDocConstants.API_TITLE)
                        .version(ApiDocConstants.API_VERSION)
                        .description(ApiDocConstants.API_DESCRIPTION))
                .components(new Components().addSecuritySchemes(ApiDocConstants.SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme(ApiDocConstants.SECURITY_SCHEME_TYPE)
                                .bearerFormat(ApiDocConstants.SECURITY_BEARER_FORMAT)));
    }
}