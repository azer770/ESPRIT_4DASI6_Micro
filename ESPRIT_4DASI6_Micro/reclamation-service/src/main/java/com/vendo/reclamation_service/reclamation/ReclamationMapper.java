package com.vendo.reclamation_service.reclamation;

import com.vendo.reclamation_service.category.ReclamationCategory;
import com.vendo.reclamation_service.category.ReclamationCategoryMapper;

public class ReclamationMapper {

    private ReclamationMapper() {}

    public static Reclamation toEntity(ReclamationRequest request, ReclamationCategory category) {
        Reclamation reclamation = new Reclamation();
        reclamation.setCustomerId(request.customerId());
        reclamation.setOrderId(request.orderId());
        reclamation.setLivraisonId(request.livraisonId());
        reclamation.setSubject(request.subject().trim());
        reclamation.setDescription(request.description().trim());
        if (request.priority() != null) {
            reclamation.setPriority(request.priority());
        } else if (category != null && category.getDefaultPriority() != null) {
            reclamation.setPriority(category.getDefaultPriority());
        } else {
            reclamation.setPriority(Priority.MEDIUM);
        }
        reclamation.setStatus(ReclamationStatus.OPEN);
        reclamation.setAssignedAgent(request.assignedAgent());
        reclamation.setResolutionNote(request.resolutionNote());
        reclamation.setCategory(category);
        return reclamation;
    }

    public static ReclamationResponse toResponse(Reclamation reclamation) {
        return new ReclamationResponse(
                reclamation.getId(),
                reclamation.getReference(),
                reclamation.getCustomerId(),
                reclamation.getOrderId(),
                reclamation.getLivraisonId(),
                reclamation.getSubject(),
                reclamation.getDescription(),
                reclamation.getStatus(),
                reclamation.getPriority(),
                reclamation.getAssignedAgent(),
                reclamation.getResolutionNote(),
                reclamation.getCategory() != null ? ReclamationCategoryMapper.toResponse(reclamation.getCategory()) : null,
                reclamation.getCreatedAt(),
                reclamation.getUpdatedAt(),
                reclamation.getResolvedAt()
        );
    }
}
