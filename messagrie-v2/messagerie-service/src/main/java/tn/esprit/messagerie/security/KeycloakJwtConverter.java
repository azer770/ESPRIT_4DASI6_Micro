package tn.esprit.messagerie.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import tn.esprit.messagerie.commun.RoleParticipant;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Convertit un JWT Keycloak en UsernamePasswordAuthenticationToken portant AuthenticatedUser. */
public class KeycloakJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<String> roles = extractRoles(jwt);
        Long userId = extractUserId(jwt);
        RoleParticipant role = resolveParticipantRole(roles);

        List<GrantedAuthority> authorities = roles.stream()
                .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                .toList();

        AuthenticatedUser principal = new AuthenticatedUser(userId, role);
        return new UsernamePasswordAuthenticationToken(principal, jwt, authorities);
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Jwt jwt) {
        Object realmAccessObj = jwt.getClaim("realm_access");
        if (!(realmAccessObj instanceof Map<?, ?> realmAccess)) {
            return List.of();
        }
        Object rolesObj = realmAccess.get("roles");
        if (!(rolesObj instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream().map(Object::toString).toList();
    }

    private Long extractUserId(Jwt jwt) {
        Object claim = jwt.getClaim("userId");
        if (claim instanceof Number n) {
            return n.longValue();
        }
        if (claim instanceof String s && !s.isBlank()) {
            try {
                return Long.parseLong(s.trim());
            } catch (NumberFormatException ignored) {}
        }
        throw new IllegalArgumentException("Claim userId manquant ou invalide dans le token Keycloak");
    }

    private RoleParticipant resolveParticipantRole(List<String> roles) {
        if (roles.contains("SUPPORT") || roles.contains("ADMIN")) {
            return RoleParticipant.SUPPORT;
        }
        if (roles.contains("VENDEUR")) {
            return RoleParticipant.VENDEUR;
        }
        return RoleParticipant.CLIENT;
    }
}
