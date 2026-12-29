package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.reclamation.Priority;
import com.vendo.reclamation_service.reclamation.Reclamation;
import com.vendo.reclamation_service.reclamation.ReclamationRepository;
import com.vendo.reclamation_service.reclamation.ReclamationStatus;
import com.vendo.reclamation_service.reply.ReclamationReplyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReclamationEventConsumerTest {

    @Mock
    private ReclamationRepository reclamationRepository;

    @Mock
    private ReclamationReplyRepository replyRepository;

    @Mock
    private ReclamationEventProducer eventProducer;

    @InjectMocks
    private ReclamationEventConsumer consumer;

    @Test
    void failedDeliveryCreatesHighPriorityReclamationOnce() {
        DeliveryStatusChangedEvent event = new DeliveryStatusChangedEvent(88L, 12L, "ECHEC", 99L, "Client absent");
        when(reclamationRepository.existsByLivraisonId("99")).thenReturn(false);
        when(reclamationRepository.save(any(Reclamation.class))).thenAnswer(inv -> {
            Reclamation r = inv.getArgument(0);
            r.setId(7L);
            r.setReference("REC-AUTO0007");
            return r;
        });

        consumer.handleLivraisonEvent(event);

        ArgumentCaptor<Reclamation> captor = ArgumentCaptor.forClass(Reclamation.class);
        verify(reclamationRepository).save(captor.capture());
        Reclamation saved = captor.getValue();
        assertThat(saved.getCustomerId()).isEqualTo(12L);
        assertThat(saved.getOrderId()).isEqualTo("88");
        assertThat(saved.getLivraisonId()).isEqualTo("99");
        assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(saved.getStatus()).isEqualTo(ReclamationStatus.OPEN);
        verify(eventProducer).publishCreated(saved);
    }

    @Test
    void duplicateFailedDeliveryEventIsIgnored() {
        DeliveryStatusChangedEvent event = new DeliveryStatusChangedEvent(88L, 12L, "ECHEC", 99L, "Client absent");
        when(reclamationRepository.existsByLivraisonId("99")).thenReturn(true);

        consumer.handleLivraisonEvent(event);

        verify(reclamationRepository, never()).save(any());
        verify(eventProducer, never()).publishCreated(any());
    }

    @Test
    void nonFailedDeliveryDoesNotCreateReclamation() {
        consumer.handleLivraisonEvent(new DeliveryStatusChangedEvent(88L, 12L, "LIVREE", 99L, null));

        verify(reclamationRepository, never()).save(any());
        verify(eventProducer, never()).publishCreated(any());
    }
}
