package com.portfolio.datasanitizer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("DataSanitizer AI")
                .version("v1")
                .description("API de sanitização e enriquecimento de dados com Spring AI"));
    }
}
