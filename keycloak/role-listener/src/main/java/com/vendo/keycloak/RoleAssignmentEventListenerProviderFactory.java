package com.vendo.keycloak;

import org.keycloak.Config;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public class RoleAssignmentEventListenerProviderFactory implements EventListenerProviderFactory {

    public static final String PROVIDER_ID = "vendo-role-listener";

    @Override
    public EventListenerProvider create(KeycloakSession session) {
        return new RoleAssignmentEventListenerProvider(session);
    }

    @Override
    public void init(Config.Scope config) {
        // No config needed
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
        // No post-init needed
    }

    @Override
    public void close() {
        // Nothing to close
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
