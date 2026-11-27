package com.esprit.livraison.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI livraisonOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Livraison Service API")
                        .description("API REST pour la gestion des livraisons, paiements et transporteurs")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ESPRIT")
                                .email("contact@esprit.tn")));
    }
}
