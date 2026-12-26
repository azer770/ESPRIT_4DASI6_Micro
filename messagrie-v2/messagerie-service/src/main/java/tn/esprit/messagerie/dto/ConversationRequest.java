package tn.esprit.messagerie.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.messagerie.commun.RoleParticipant;
import tn.esprit.messagerie.commun.TypeConversation;

public record ConversationRequest(
    @NotNull(message = "Le type de conversation est obligatoire")
    TypeConversation type,
    String productId,
    Long ticketId,
    @NotNull(message = "otherParticipantId est obligatoire")
    Long otherParticipantId,
    RoleParticipant otherParticipantRole
) {}
