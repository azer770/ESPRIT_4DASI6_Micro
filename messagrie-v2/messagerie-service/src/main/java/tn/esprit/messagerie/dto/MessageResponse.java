package tn.esprit.messagerie.dto;

import java.time.LocalDateTime;

public record MessageResponse(
    Long id,
    Long conversationId,
    String contenu,
    Long senderId,
    LocalDateTime dateEnvoi,
    Boolean lu
) {}
