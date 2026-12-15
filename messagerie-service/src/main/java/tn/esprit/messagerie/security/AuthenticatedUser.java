package tn.esprit.messagerie.security;

import tn.esprit.messagerie.commun.RoleParticipant;

public record AuthenticatedUser(
    Long userId,
    RoleParticipant role
) {}
