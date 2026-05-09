package com.example.moviedashboard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieDashboardOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Movie Dashboard API")
                .description("Sample REST API for managing movies, genres and reviews")
                .version("v1.0.0"));
    }
}
