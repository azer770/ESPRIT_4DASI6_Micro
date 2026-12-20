package com.vendo.reclamation_service.reply;

import com.vendo.reclamation_service.reclamation.Reclamation;

public class ReclamationReplyMapper {

    private ReclamationReplyMapper() {}

    public static ReclamationReply toEntity(ReclamationReplyRequest request, Reclamation reclamation) {
        ReclamationReply reply = new ReclamationReply();
        reply.setReclamation(reclamation);
        reply.setAuthorId(request.authorId().trim());
        reply.setAuthorRole(request.authorRole());
        reply.setMessage(request.message().trim());
        reply.setInternalNote(Boolean.TRUE.equals(request.internalNote()));
        return reply;
    }

    public static ReclamationReplyResponse toResponse(ReclamationReply reply) {
        return new ReclamationReplyResponse(
                reply.getId(),
                reply.getReclamation().getId(),
                reply.getReclamation().getReference(),
                reply.getAuthorId(),
                reply.getAuthorRole(),
                reply.getMessage(),
                reply.isInternalNote(),
                reply.getCreatedAt()
        );
    }
}
