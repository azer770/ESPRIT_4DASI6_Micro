package com.vendo.reclamation_service.reclamation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReclamationRequest(

        @NotNull(message = "customerId is required")
        Long customerId,

        @Size(max = 100, message = "orderId must be at most 100 characters")
        String orderId,

        @Size(max = 100, message = "livraisonId must be at most 100 characters")
        String livraisonId,

        @NotBlank(message = "subject is required")
        @Size(max = 150, message = "subject must be at most 150 characters")
        String subject,

        @NotBlank(message = "description is required")
        @Size(max = 5000, message = "description must be at most 5000 characters")
        String description,

        Priority priority,

        Long categoryId,

        @Size(max = 100, message = "assignedAgent must be at most 100 characters")
        String assignedAgent,

        @Size(max = 2000, message = "resolutionNote must be at most 2000 characters")
        String resolutionNote
) {}
