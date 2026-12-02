package com.bookapi.main.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides metadata displayed by the generated OpenAPI documentation. */
@Configuration
public class OpenApiConfig {

    /** Creates the OpenAPI title, description, and version metadata. */
    @Bean
    public OpenAPI bookapiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BookAPI")
                        .description("API for managing books and user interactions")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}