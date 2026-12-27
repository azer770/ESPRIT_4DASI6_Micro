package com.vendo.reclamation_service.category;

import com.vendo.reclamation_service.reclamation.Priority;

public record ReclamationCategoryResponse(
        Long id,
        String name,
        String description,
        Priority defaultPriority,
        int slaHours,
        boolean active
) {}
