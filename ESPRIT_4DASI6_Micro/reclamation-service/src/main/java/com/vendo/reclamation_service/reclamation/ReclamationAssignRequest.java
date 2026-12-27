package com.vendo.reclamation_service.reclamation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReclamationAssignRequest(

        @NotBlank(message = "assignedAgent is required")
        @Size(max = 100, message = "assignedAgent must be at most 100 characters")
        String assignedAgent
) {}
