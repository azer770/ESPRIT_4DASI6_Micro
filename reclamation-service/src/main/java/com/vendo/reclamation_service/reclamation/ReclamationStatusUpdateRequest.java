package com.vendo.reclamation_service.reclamation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReclamationStatusUpdateRequest(

        @NotNull(message = "status is required")
        ReclamationStatus status,

        @Size(max = 100, message = "assignedAgent must be at most 100 characters")
        String assignedAgent,

        @Size(max = 2000, message = "resolutionNote must be at most 2000 characters")
        String resolutionNote
) {}
