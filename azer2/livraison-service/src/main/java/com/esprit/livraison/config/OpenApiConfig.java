package com.esprit.livraison.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
@OpenAPIDefinition(
        security = {
                @SecurityRequirement(name = "keycloak"),
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@SecurityScheme(
        name = "keycloak",
        type = SecuritySchemeType.OAUTH2,
        flows = @OAuthFlows(
                authorizationCode = @OAuthFlow(
                        authorizationUrl = "${KEYCLOAK_AUTH_URL:http://localhost:8080/realms/ecommerce/protocol/openid-connect/auth}",
                        tokenUrl = "${KEYCLOAK_TOKEN_URL:http://localhost:8080/realms/ecommerce/protocol/openid-connect/token}"
                )
        )
)
public class OpenApiConfig {

    @Bean
    public OpenAPI livraisonOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Livraison Service API")
                        .description("API REST pour la gestion des livraisons, paiements (SUR_PLACE / EN_LIGNE via Konnect) et transporteurs")
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("ESPRIT")
                                .email("contact@esprit.tn")));
    }

    /** RestTemplate utilisé par KonnectGateway pour appeler l'API Konnect. */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
