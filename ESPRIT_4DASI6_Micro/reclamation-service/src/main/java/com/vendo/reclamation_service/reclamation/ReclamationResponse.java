package com.vendo.reclamation_service.reclamation;

import com.vendo.reclamation_service.category.ReclamationCategoryResponse;

import java.time.LocalDateTime;

public record ReclamationResponse(
        Long id,
        String reference,
        Long customerId,
        String orderId,
        String livraisonId,
        String subject,
        String description,
        ReclamationStatus status,
        Priority priority,
        String assignedAgent,
        String resolutionNote,
        ReclamationCategoryResponse category,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt
) {}
