package com.vendo.reclamation_service.reply;

import com.vendo.reclamation_service.exception.ConflictException;
import com.vendo.reclamation_service.reclamation.Priority;
import com.vendo.reclamation_service.reclamation.Reclamation;
import com.vendo.reclamation_service.reclamation.ReclamationRepository;
import com.vendo.reclamation_service.reclamation.ReclamationStatus;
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
class ReclamationReplyServiceTest {

    @Mock
    private ReclamationReplyRepository replyRepository;

    @Mock
    private ReclamationRepository reclamationRepository;

    @InjectMocks
    private ReclamationReplyService service;

    @Test
    void customerReplyOnWaitingCustomerTransitionsToInProgress() {
        Reclamation reclamation = new Reclamation();
        reclamation.setId(3L);
        reclamation.setReference("REC-00000003");
        reclamation.setStatus(ReclamationStatus.WAITING_CUSTOMER);
        reclamation.setPriority(Priority.MEDIUM);

        when(reclamationRepository.findById(3L)).thenReturn(Optional.of(reclamation));
        when(replyRepository.save(any(ReclamationReply.class))).thenAnswer(inv -> {
            ReclamationReply r = inv.getArgument(0);
            r.setId(50L);
            return r;
        });

        ReclamationReplyResponse response = service.createForReclamation(
                3L,
                new ReclamationReplyRequest(null, "42", AuthorRole.CUSTOMER, "Voici les photos", false)
        );

        assertThat(response.id()).isEqualTo(50L);
        assertThat(reclamation.getStatus()).isEqualTo(ReclamationStatus.IN_PROGRESS);
        verify(reclamationRepository).save(reclamation);
    }

    @Test
    void nonSystemReplyOnClosedReclamationThrowsConflict() {
        Reclamation closed = new Reclamation();
        closed.setId(4L);
        closed.setStatus(ReclamationStatus.CLOSED);

        when(reclamationRepository.findById(4L)).thenReturn(Optional.of(closed));

        assertThatThrownBy(() -> service.createForReclamation(
                4L,
                new ReclamationReplyRequest(null, "42", AuthorRole.CUSTOMER, "Test", false)
        )).isInstanceOf(ConflictException.class);
    }
}
