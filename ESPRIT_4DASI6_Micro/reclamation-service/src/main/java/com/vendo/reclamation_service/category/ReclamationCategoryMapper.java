package com.vendo.reclamation_service.category;

import com.vendo.reclamation_service.reclamation.Priority;

public class ReclamationCategoryMapper {

    private ReclamationCategoryMapper() {}

    public static ReclamationCategory toEntity(ReclamationCategoryRequest request) {
        ReclamationCategory category = new ReclamationCategory();
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setDefaultPriority(request.defaultPriority() != null ? request.defaultPriority() : Priority.MEDIUM);
        category.setSlaHours(request.slaHours() != null ? request.slaHours() : 48);
        category.setActive(request.active() == null || request.active());
        return category;
    }

    public static ReclamationCategoryResponse toResponse(ReclamationCategory category) {
        return new ReclamationCategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getDefaultPriority(),
                category.getSlaHours(),
                category.isActive()
        );
    }
}
