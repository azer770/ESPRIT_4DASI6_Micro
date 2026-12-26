package tn.esprit.messagerie.dto;

import tn.esprit.messagerie.commun.RoleParticipant;
import tn.esprit.messagerie.commun.TypeConversation;

import java.time.LocalDateTime;
import java.util.List;

public record ConversationResponse(
    Long id,
    TypeConversation type,
    String productId,
    Long ticketId,
    LocalDateTime dateCreation,
    Boolean active,
    List<ParticipantDTO> participants,
    long unreadCount
) {
    public record ParticipantDTO(Long id, Long userId, RoleParticipant role) {}
}
