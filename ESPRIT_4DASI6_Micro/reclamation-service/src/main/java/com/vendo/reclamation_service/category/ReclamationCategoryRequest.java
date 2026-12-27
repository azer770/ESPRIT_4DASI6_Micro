package com.vendo.reclamation_service.category;

import com.vendo.reclamation_service.reclamation.Priority;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReclamationCategoryRequest(

        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @Size(max = 255, message = "description must be at most 255 characters")
        String description,

        Priority defaultPriority,

        @Min(value = 1, message = "slaHours must be >= 1")
        Integer slaHours,

        Boolean active
) {}
