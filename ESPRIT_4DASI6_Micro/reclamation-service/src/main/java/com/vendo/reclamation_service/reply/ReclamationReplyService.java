package com.vendo.reclamation_service.reply;

import com.vendo.reclamation_service.exception.BadRequestException;
import com.vendo.reclamation_service.exception.ConflictException;
import com.vendo.reclamation_service.exception.ResourceNotFoundException;
import com.vendo.reclamation_service.reclamation.Reclamation;
import com.vendo.reclamation_service.reclamation.ReclamationRepository;
import com.vendo.reclamation_service.reclamation.ReclamationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReclamationReplyService {

    private final ReclamationReplyRepository replyRepository;
    private final ReclamationRepository reclamationRepository;

    public ReclamationReplyService(ReclamationReplyRepository replyRepository,
                                   ReclamationRepository reclamationRepository) {
        this.replyRepository = replyRepository;
        this.reclamationRepository = reclamationRepository;
    }

    public ReclamationReplyResponse create(ReclamationReplyRequest request) {
        if (request.reclamationId() == null) {
            throw new BadRequestException("reclamationId is required");
        }
        return createForReclamation(request.reclamationId(), request);
    }

    public ReclamationReplyResponse createForReclamation(Long reclamationId, ReclamationReplyRequest request) {
        Reclamation reclamation = reclamationRepository.findById(reclamationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with id: " + reclamationId));

        if (reclamation.getStatus() == ReclamationStatus.CLOSED && request.authorRole() != AuthorRole.SYSTEM) {
            throw new ConflictException("Cannot add a reply to a CLOSED reclamation");
        }

        ReclamationReply reply = ReclamationReplyMapper.toEntity(request, reclamation);
        ReclamationReply saved = replyRepository.save(reply);

        // Transitions automatiques selon l'auteur de la réponse
        if (!reply.isInternalNote()) {
            if (reply.getAuthorRole() == AuthorRole.CUSTOMER
                    && reclamation.getStatus() == ReclamationStatus.WAITING_CUSTOMER) {
                reclamation.setStatus(ReclamationStatus.IN_PROGRESS);
                reclamationRepository.save(reclamation);
            } else if ((reply.getAuthorRole() == AuthorRole.AGENT || reply.getAuthorRole() == AuthorRole.ADMIN)
                    && reclamation.getStatus() == ReclamationStatus.OPEN) {
                reclamation.setStatus(ReclamationStatus.IN_PROGRESS);
                reclamationRepository.save(reclamation);
            }
        }

        return ReclamationReplyMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReclamationReplyResponse> findAll() {
        return replyRepository.findAll().stream()
                .map(ReclamationReplyMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReclamationReplyResponse findById(Long id) {
        return replyRepository.findById(id)
                .map(ReclamationReplyMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("ReclamationReply not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ReclamationReplyResponse> findByReclamationId(Long reclamationId) {
        if (!reclamationRepository.existsById(reclamationId)) {
            throw new ResourceNotFoundException("Reclamation not found with id: " + reclamationId);
        }
        return replyRepository.findByReclamationIdOrderByCreatedAtAsc(reclamationId).stream()
                .map(ReclamationReplyMapper::toResponse)
                .toList();
    }

    public ReclamationReplyResponse update(Long id, ReclamationReplyRequest request) {
        ReclamationReply existing = replyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReclamationReply not found with id: " + id));

        existing.setAuthorId(request.authorId().trim());
        existing.setAuthorRole(request.authorRole());
        existing.setMessage(request.message().trim());
        if (request.internalNote() != null) {
            existing.setInternalNote(request.internalNote());
        }
        return ReclamationReplyMapper.toResponse(replyRepository.save(existing));
    }

    public void delete(Long id) {
        if (!replyRepository.existsById(id)) {
            throw new ResourceNotFoundException("ReclamationReply not found with id: " + id);
        }
        replyRepository.deleteById(id);
    }
}
