package com.vendo.fidelite_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fideliteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fidelite Service API")
                        .description("Microservice de gestion de la fidélité client — Vendo")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Vendo Team")
                                .email("contact@vendo.com")));
    }
}
