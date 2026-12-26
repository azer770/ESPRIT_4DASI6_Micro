package com.vendo.reclamation_service.reclamation;

import com.vendo.reclamation_service.category.ReclamationCategory;
import com.vendo.reclamation_service.category.ReclamationCategoryRepository;
import com.vendo.reclamation_service.exception.ConflictException;
import com.vendo.reclamation_service.exception.ResourceNotFoundException;
import com.vendo.reclamation_service.messaging.ReclamationEventProducer;
import com.vendo.reclamation_service.reply.ReclamationReplyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ReclamationService {

    private static final Map<ReclamationStatus, Set<ReclamationStatus>> ALLOWED_TRANSITIONS = Map.of(
            ReclamationStatus.OPEN, Set.of(
                    ReclamationStatus.IN_PROGRESS,
                    ReclamationStatus.WAITING_CUSTOMER,
                    ReclamationStatus.RESOLVED,
                    ReclamationStatus.REJECTED,
                    ReclamationStatus.CLOSED
            ),
            ReclamationStatus.IN_PROGRESS, Set.of(
                    ReclamationStatus.OPEN,
                    ReclamationStatus.WAITING_CUSTOMER,
                    ReclamationStatus.RESOLVED,
                    ReclamationStatus.REJECTED,
                    ReclamationStatus.CLOSED
            ),
            ReclamationStatus.WAITING_CUSTOMER, Set.of(
                    ReclamationStatus.IN_PROGRESS,
                    ReclamationStatus.RESOLVED,
                    ReclamationStatus.REJECTED,
                    ReclamationStatus.CLOSED
            ),
            ReclamationStatus.RESOLVED, Set.of(
                    ReclamationStatus.IN_PROGRESS,
                    ReclamationStatus.CLOSED
            ),
            ReclamationStatus.REJECTED, Set.of(
                    ReclamationStatus.OPEN,
                    ReclamationStatus.CLOSED
            ),
            ReclamationStatus.CLOSED, Set.of()
    );

    private final ReclamationRepository reclamationRepository;
    private final ReclamationCategoryRepository categoryRepository;
    private final ReclamationReplyRepository replyRepository;
    private final ReclamationEventProducer eventProducer;

    public ReclamationService(ReclamationRepository reclamationRepository,
                              ReclamationCategoryRepository categoryRepository,
                              ReclamationReplyRepository replyRepository,
                              ReclamationEventProducer eventProducer) {
        this.reclamationRepository = reclamationRepository;
        this.categoryRepository = categoryRepository;
        this.replyRepository = replyRepository;
        this.eventProducer = eventProducer;
    }

    public ReclamationResponse create(ReclamationRequest request) {
        ReclamationCategory category = resolveCategory(request.categoryId());
        Reclamation entity = ReclamationMapper.toEntity(request, category);
        Reclamation saved = reclamationRepository.save(entity);
        eventProducer.publishCreated(saved);
        eventProducer.publishSupportTicket(saved);
        return ReclamationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> findAll(ReclamationStatus status,
                                             Priority priority,
                                             Long customerId,
                                             Long categoryId,
                                             String orderId,
                                             String keyword) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String normalizedOrderId = (orderId == null || orderId.isBlank()) ? null : orderId.trim();
        return reclamationRepository.search(status, priority, customerId, categoryId, normalizedOrderId, normalizedKeyword)
                .stream()
                .map(ReclamationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReclamationResponse findById(Long id) {
        return reclamationRepository.findById(id)
                .map(ReclamationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public ReclamationResponse findByReference(String reference) {
        return reclamationRepository.findByReference(reference)
                .map(ReclamationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with reference: " + reference));
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> findByCustomerId(Long customerId) {
        return reclamationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(ReclamationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> findByOrderId(String orderId) {
        return reclamationRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                .map(ReclamationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> findByStatus(ReclamationStatus status) {
        return reclamationRepository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(ReclamationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReclamationStatsResponse getStats() {
        long total = reclamationRepository.count();
        Map<ReclamationStatus, Long> byStatus = new EnumMap<>(ReclamationStatus.class);
        for (ReclamationStatus status : ReclamationStatus.values()) {
            byStatus.put(status, reclamationRepository.countByStatus(status));
        }
        Map<Priority, Long> byPriority = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            byPriority.put(priority, reclamationRepository.countByPriority(priority));
        }
        return new ReclamationStatsResponse(total, byStatus, byPriority);
    }

    public ReclamationResponse update(Long id, ReclamationRequest request) {
        Reclamation existing = reclamationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with id: " + id));

        ReclamationCategory category = resolveCategory(request.categoryId());
        existing.setCustomerId(request.customerId());
        existing.setOrderId(request.orderId());
        existing.setLivraisonId(request.livraisonId());
        existing.setSubject(request.subject().trim());
        existing.setDescription(request.description().trim());
        if (request.priority() != null) {
            existing.setPriority(request.priority());
        } else if (category != null && category.getDefaultPriority() != null) {
            existing.setPriority(category.getDefaultPriority());
        }
        existing.setCategory(category);
        existing.setAssignedAgent(request.assignedAgent());
        existing.setResolutionNote(request.resolutionNote());

        Reclamation saved = reclamationRepository.save(existing);
        eventProducer.publishSupportTicket(saved);
        return ReclamationMapper.toResponse(saved);
    }

    public ReclamationResponse updateStatus(Long id, ReclamationStatusUpdateRequest request) {
        Reclamation existing = reclamationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with id: " + id));

        ReclamationStatus current = existing.getStatus();
        ReclamationStatus target = request.status();

        if (current != target) {
            Set<ReclamationStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
            if (!allowed.contains(target)) {
                throw new ConflictException("Invalid status transition from " + current + " to " + target);
            }
            existing.setStatus(target);
            if (target == ReclamationStatus.RESOLVED || target == ReclamationStatus.REJECTED || target == ReclamationStatus.CLOSED) {
                if (existing.getResolvedAt() == null) {
                    existing.setResolvedAt(LocalDateTime.now());
                }
            } else {
                existing.setResolvedAt(null);
            }
        }

        if (request.assignedAgent() != null && !request.assignedAgent().isBlank()) {
            existing.setAssignedAgent(request.assignedAgent().trim());
            eventProducer.publishSupportTicket(existing);
        }
        if (request.resolutionNote() != null) {
            existing.setResolutionNote(request.resolutionNote().trim());
        }

        Reclamation saved = reclamationRepository.save(existing);
        if (target == ReclamationStatus.RESOLVED) {
            eventProducer.publishResolved(saved);
        } else {
            eventProducer.publishStatusUpdated(saved);
        }
        return ReclamationMapper.toResponse(saved);
    }

    public ReclamationResponse assignAgent(Long id, ReclamationAssignRequest request) {
        Reclamation existing = reclamationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamation not found with id: " + id));

        if (existing.getStatus() == ReclamationStatus.CLOSED) {
            throw new ConflictException("Cannot assign an agent to a CLOSED reclamation");
        }

        existing.setAssignedAgent(request.assignedAgent().trim());
        if (existing.getStatus() == ReclamationStatus.OPEN) {
            existing.setStatus(ReclamationStatus.IN_PROGRESS);
        }

        Reclamation saved = reclamationRepository.save(existing);
        eventProducer.publishSupportTicket(saved);
        eventProducer.publishStatusUpdated(saved);
        return ReclamationMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!reclamationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reclamation not found with id: " + id);
        }
        replyRepository.deleteByReclamationId(id);
        reclamationRepository.deleteById(id);
    }

    private ReclamationCategory resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("ReclamationCategory not found with id: " + categoryId));
    }
}
