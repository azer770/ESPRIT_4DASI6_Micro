package com.vendo.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Convertisseur JWT : lit les rôles depuis resource_access → apiGateway → roles
     * et les transforme en ROLE_admin, ROLE_user pour Spring Security.
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractRoles);
        return converter;
    }

    private Collection<GrantedAuthority> extractRoles(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess == null) return Collections.emptyList();

        Object clientAccess = resourceAccess.get("apiGateway");
        if (!(clientAccess instanceof Map)) return Collections.emptyList();

        @SuppressWarnings("unchecked")
        Map<String, Object> clientMap = (Map<String, Object>) clientAccess;
        Object rolesObj = clientMap.get("roles");
        if (!(rolesObj instanceof List)) return Collections.emptyList();

        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) rolesObj;
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    /**
     * Règles de sécurité :
     * - /eureka/**                                  → public (Eureka doit rester accessible)
     * - GET sur /api/**                             → user ou admin
     * - POST /api/reclamations (+ replies)          → user ou admin (un client peut créer/répondre à une réclamation)
     * - POST/PUT/PATCH/DELETE sur le reste de /api/ → admin seulement
     * - tout le reste                               → authentifié
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/eureka/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("user", "admin")
                .requestMatchers(HttpMethod.POST, "/api/reclamations", "/api/reclamations/*/replies", "/api/reclamation-replies").hasAnyRole("user", "admin")
                .requestMatchers(HttpMethod.POST, "/api/**").hasRole("admin")
                .requestMatchers(HttpMethod.PUT, "/api/**").hasRole("admin")
                .requestMatchers(HttpMethod.PATCH, "/api/**").hasRole("admin")
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("admin")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );
        return http.build();
    }
}
