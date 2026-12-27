package tn.esprit.messagerie.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.messagerie.commun.RoleParticipant;

public record ParticipantRequest(
    @NotNull(message = "userId est obligatoire")
    Long userId,
    @NotNull(message = "role est obligatoire")
    RoleParticipant role
) {}
