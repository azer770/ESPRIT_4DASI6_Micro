package com.vendo.reclamation_service.reclamation;

import com.vendo.reclamation_service.category.ReclamationCategory;
import com.vendo.reclamation_service.category.ReclamationCategoryRepository;
import com.vendo.reclamation_service.exception.ConflictException;
import com.vendo.reclamation_service.exception.ResourceNotFoundException;
import com.vendo.reclamation_service.messaging.ReclamationEventProducer;
import com.vendo.reclamation_service.reply.ReclamationReplyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReclamationServiceTest {

    @Mock
    private ReclamationRepository reclamationRepository;

    @Mock
    private ReclamationCategoryRepository categoryRepository;

    @Mock
    private ReclamationReplyRepository replyRepository;

    @Mock
    private ReclamationEventProducer eventProducer;

    @InjectMocks
    private ReclamationService service;

    @Test
    void createInheritsCategoryDefaultPriorityAndPublishesEvent() {
        ReclamationCategory category = new ReclamationCategory();
        category.setId(5L);
        category.setName("Livraison");
        category.setDefaultPriority(Priority.HIGH);
        category.setSlaHours(24);
        category.setActive(true);

        when(categoryRepository.findById(5L)).thenReturn(Optional.of(category));
        when(reclamationRepository.save(any(Reclamation.class))).thenAnswer(inv -> {
            Reclamation r = inv.getArgument(0);
            r.setId(1L);
            r.setReference("REC-12345678");
            return r;
        });

        ReclamationRequest request = new ReclamationRequest(
                42L, "CMD-100", "LIV-200", "Colis endommagé", "Boîte ouverte à la réception",
                null, 5L, null, null
        );

        ReclamationResponse response = service.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.priority()).isEqualTo(Priority.HIGH);
        assertThat(response.status()).isEqualTo(ReclamationStatus.OPEN);
        assertThat(response.category().name()).isEqualTo("Livraison");
        verify(eventProducer).publishCreated(any(Reclamation.class));
    }

    @Test
    void updateStatusToResolvedSetsResolvedAtAndPublishesResolvedEvent() {
        Reclamation existing = new Reclamation();
        existing.setId(10L);
        existing.setReference("REC-ABCDEF12");
        existing.setCustomerId(7L);
        existing.setSubject("Produit manquant");
        existing.setDescription("Un article manque");
        existing.setStatus(ReclamationStatus.IN_PROGRESS);
        existing.setPriority(Priority.MEDIUM);

        when(reclamationRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(reclamationRepository.save(any(Reclamation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReclamationResponse response = service.updateStatus(
                10L,
                new ReclamationStatusUpdateRequest(ReclamationStatus.RESOLVED, "agent-1", "Remboursement effectué")
        );

        assertThat(response.status()).isEqualTo(ReclamationStatus.RESOLVED);
        assertThat(response.resolvedAt()).isNotNull();
        assertThat(response.resolutionNote()).isEqualTo("Remboursement effectué");
        verify(eventProducer).publishResolved(existing);
    }

    @Test
    void updateStatusFromClosedThrowsConflict() {
        Reclamation closed = new Reclamation();
        closed.setId(11L);
        closed.setStatus(ReclamationStatus.CLOSED);
        closed.setPriority(Priority.LOW);

        when(reclamationRepository.findById(11L)).thenReturn(Optional.of(closed));

        assertThatThrownBy(() -> service.updateStatus(
                11L,
                new ReclamationStatusUpdateRequest(ReclamationStatus.OPEN, null, null)
        )).isInstanceOf(ConflictException.class);
    }

    @Test
    void assignAgentMovesOpenReclamationToInProgress() {
        Reclamation existing = new Reclamation();
        existing.setId(12L);
        existing.setStatus(ReclamationStatus.OPEN);
        existing.setPriority(Priority.MEDIUM);

        when(reclamationRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(reclamationRepository.save(any(Reclamation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReclamationResponse response = service.assignAgent(12L, new ReclamationAssignRequest("sarah"));

        assertThat(response.assignedAgent()).isEqualTo("sarah");
        assertThat(response.status()).isEqualTo(ReclamationStatus.IN_PROGRESS);
        verify(eventProducer).publishStatusUpdated(existing);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(reclamationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
