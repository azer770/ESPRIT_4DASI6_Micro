package com.vendo.keycloak;

import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.RoleModel;
import org.keycloak.models.UserModel;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class RoleAssignmentEventListenerProvider implements EventListenerProvider {

    private static final Logger LOG = Logger.getLogger(RoleAssignmentEventListenerProvider.class.getName());
    private static final Set<String> ALLOWED_ROLES = Set.of("CLIENT", "VENDEUR");
    private static final String DEFAULT_ROLE = "CLIENT";
    private static final long MIN_USER_ID = 100L;

    private final KeycloakSession session;

    public RoleAssignmentEventListenerProvider(KeycloakSession session) {
        this.session = session;
    }

    @Override
    public void onEvent(Event event) {
        if (!EventType.REGISTER.equals(event.getType())) {
            return;
        }
        try {
            RealmModel realm = session.realms().getRealm(event.getRealmId());
            if (realm == null) {
                return;
            }
            UserModel user = session.users().getUserById(realm, event.getUserId());
            if (user == null) {
                LOG.warning("Registered user not found for ID: " + event.getUserId());
                return;
            }

            String requestedRole = user.getFirstAttribute("role");
            String selectedRole = normalizeRole(requestedRole);
            user.setSingleAttribute("role", selectedRole);

            RoleModel role = realm.getRole(selectedRole);
            if (role != null && !user.hasRole(role)) {
                user.grantRole(role);
                LOG.info("Assigned realm role '" + selectedRole + "' to newly registered user '" + user.getUsername() + "'");
            } else if (role == null) {
                LOG.warning("Realm role '" + selectedRole + "' not found in realm '" + realm.getName() + "'");
            }

            String existingUserId = user.getFirstAttribute("userId");
            if (existingUserId == null || existingUserId.isBlank()) {
                long nextUserId = computeNextUserId(realm);
                user.setSingleAttribute("userId", String.valueOf(nextUserId));
                LOG.info("Assigned userId '" + nextUserId + "' to newly registered user '" + user.getUsername() + "'");
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to assign role and userId on user registration", e);
        }
    }

    private String normalizeRole(String raw) {
        if (raw == null) {
            return DEFAULT_ROLE;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return ALLOWED_ROLES.contains(normalized) ? normalized : DEFAULT_ROLE;
    }

    private long computeNextUserId(RealmModel realm) {
        long maxId = MIN_USER_ID - 1;
        try (Stream<UserModel> users = session.users().searchForUserStream(realm, Map.of(), 0, 5000)) {
            maxId = users
                    .map(u -> u.getFirstAttribute("userId"))
                    .filter(val -> val != null && !val.isBlank())
                    .mapToLong(RoleAssignmentEventListenerProvider::parseLongOrZero)
                    .max()
                    .orElse(MIN_USER_ID - 1);
        }
        return Math.max(maxId + 1, MIN_USER_ID);
    }

    private static long parseLongOrZero(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    @Override
    public void onEvent(AdminEvent adminEvent, boolean includeRepresentation) {
        // Not used
    }

    @Override
    public void close() {
        // Nothing to close
    }
}
