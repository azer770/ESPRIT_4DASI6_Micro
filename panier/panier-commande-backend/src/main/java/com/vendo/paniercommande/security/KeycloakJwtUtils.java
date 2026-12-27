package com.vendo.paniercommande.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class KeycloakJwtUtils {

    private KeycloakJwtUtils() {}

    public static JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(KeycloakJwtUtils::extractRealmRoles);
        return converter;
    }

    @SuppressWarnings("unchecked")
    public static Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        Object realmAccessObj = jwt.getClaim("realm_access");
        if (!(realmAccessObj instanceof Map<?, ?> realmAccess)) {
            return List.of();
        }
        Object rolesObj = realmAccess.get("roles");
        if (!(rolesObj instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .map(Object::toString)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    public static Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            Object claim = jwt.getClaim("userId");
            if (claim instanceof Number n) {
                return n.longValue();
            }
            if (claim instanceof String s && !s.isBlank()) {
                try {
                    return Long.parseLong(s.trim());
                } catch (NumberFormatException ignored) {}
            }
        }
        return null;
    }

    public static Long resolveUserId(Authentication authentication, Long devDefaultUserId) {
        Long tokenUserId = extractUserId(authentication);
        if (tokenUserId != null) {
            return tokenUserId;
        }
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            throw new AccessDeniedException("Claim userId manquant dans le token Keycloak");
        }
        return devDefaultUserId;
    }

    public static void verifyUserAccess(Authentication authentication, Long requestedUserId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt)) {
            return; // profil dev sans Keycloak
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (isAdmin) {
            return;
        }
        Long tokenUserId = extractUserId(authentication);
        if (tokenUserId == null || !tokenUserId.equals(requestedUserId)) {
            throw new AccessDeniedException("Acces refuse pour userId=" + requestedUserId);
        }
    }
}
