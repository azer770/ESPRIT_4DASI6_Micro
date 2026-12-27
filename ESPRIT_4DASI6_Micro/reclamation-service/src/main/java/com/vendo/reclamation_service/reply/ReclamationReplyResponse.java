package com.vendo.reclamation_service.reply;

import java.time.LocalDateTime;

public record ReclamationReplyResponse(
        Long id,
        Long reclamationId,
        String reclamationReference,
        String authorId,
        AuthorRole authorRole,
        String message,
        boolean internalNote,
        LocalDateTime createdAt
) {}
