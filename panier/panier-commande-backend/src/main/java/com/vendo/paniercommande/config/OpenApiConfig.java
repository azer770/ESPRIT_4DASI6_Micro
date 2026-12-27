package com.vendo.paniercommande.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Panier & Commande Service API",
                description = "API REST pour la gestion du panier et des commandes (Keycloak OAuth2, Feign CatalogueAvis, RabbitMQ Livraison)",
                version = "1.0.0"
        ),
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
}
