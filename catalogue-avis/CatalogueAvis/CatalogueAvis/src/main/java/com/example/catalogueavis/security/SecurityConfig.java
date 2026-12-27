package com.example.catalogueavis.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Profile("!dev")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/actuator/health",
                                "/error"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/produit/mesProduits").hasAnyRole("ADMIN", "VENDEUR")
                        .requestMatchers(HttpMethod.GET,
                                "/produit/afficher*",
                                "/produit/afficher*/**",
                                "/produit/rechercherProduit",
                                "/categorie/afficher*",
                                "/categorie/afficher*/**",
                                "/avis/afficher*/**",
                                "/avis/moyenneNotes/**",
                                "/commentaire/afficher*/**",
                                "/imageProduit/afficher*/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.PUT, "/produit/ajouterStock/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/commentaire/modererCommentaire/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/produit/**", "/categorie/**", "/imageProduit/**")
                            .hasAnyRole("ADMIN", "VENDEUR")
                        .requestMatchers(HttpMethod.PUT, "/produit/**", "/categorie/**")
                            .hasAnyRole("ADMIN", "VENDEUR")
                        .requestMatchers(HttpMethod.DELETE, "/produit/**", "/categorie/**", "/imageProduit/**")
                            .hasAnyRole("ADMIN", "VENDEUR")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(KeycloakJwtUtils.jwtAuthenticationConverter())))
                .build();
    }
}
