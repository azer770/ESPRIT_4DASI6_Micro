package com.vendo.reclamation_service.reply;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReclamationReplyRequest(

        Long reclamationId,

        @NotBlank(message = "authorId is required")
        @Size(max = 100, message = "authorId must be at most 100 characters")
        String authorId,

        @NotNull(message = "authorRole is required")
        AuthorRole authorRole,

        @NotBlank(message = "message is required")
        @Size(max = 3000, message = "message must be at most 3000 characters")
        String message,

        Boolean internalNote
) {}
