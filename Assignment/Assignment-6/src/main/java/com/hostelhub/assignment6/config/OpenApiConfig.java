package com.hostelhub.assignment6.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI assignment6OpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Assignment 6 - Student REST API")
                .version("1.0.0")
                .description("Student record CRUD API with validation and centralized errors."));
    }
}
