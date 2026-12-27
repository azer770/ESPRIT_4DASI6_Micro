package tn.esprit.messagerie.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.messagerie.commun.RoleParticipant;
import tn.esprit.messagerie.commun.TicketCreatedEvent;
import tn.esprit.messagerie.commun.TypeConversation;
import tn.esprit.messagerie.dto.ConversationRequest;
import tn.esprit.messagerie.dto.ConversationResponse;
import tn.esprit.messagerie.dto.ParticipantRequest;
import tn.esprit.messagerie.entity.Conversation;
import tn.esprit.messagerie.entity.Participant;
import tn.esprit.messagerie.entity.ProcessedEvent;
import tn.esprit.messagerie.exception.ForbiddenAccessException;
import tn.esprit.messagerie.exception.ResourceNotFoundException;
import tn.esprit.messagerie.repository.ConversationRepository;
import tn.esprit.messagerie.repository.MessageRepository;
import tn.esprit.messagerie.repository.ParticipantRepository;
import tn.esprit.messagerie.repository.ProcessedEventRepository;
import tn.esprit.messagerie.security.AuthenticatedUser;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public ConversationResponse createConversation(ConversationRequest request, AuthenticatedUser currentUser) {
        validateConversationRules(request, currentUser.userId());

        Conversation conversation = Conversation.builder()
                .type(request.type())
                .productId(request.type() == TypeConversation.PRODUCT ? request.productId() : null)
                .ticketId(request.type() == TypeConversation.SUPPORT ? request.ticketId() : null)
                .active(Boolean.TRUE)
                .build();

        Conversation saved = conversationRepository.save(conversation);

        RoleParticipant otherRole = request.otherParticipantRole() != null
                ? request.otherParticipantRole()
                : (request.type() == TypeConversation.PRODUCT ? RoleParticipant.VENDEUR : RoleParticipant.SUPPORT);

        Participant creator = Participant.builder()
                .conversation(saved)
                .userId(currentUser.userId())
                .role(currentUser.role())
                .build();

        Participant other = Participant.builder()
                .conversation(saved)
                .userId(request.otherParticipantId())
                .role(otherRole)
                .build();

        participantRepository.saveAll(List.of(creator, other));
        saved.setParticipants(List.of(creator, other));

        return toResponse(saved, currentUser.userId());
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getMyConversations(AuthenticatedUser currentUser) {
        return participantRepository.findByUserId(currentUser.userId()).stream()
                .map(Participant::getConversation)
                .map(conv -> toResponse(conv, currentUser.userId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConversationResponse getConversationById(Long conversationId, AuthenticatedUser currentUser) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation introuvable : " + conversationId));

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, currentUser.userId())) {
            throw new ForbiddenAccessException("Accès refusé : vous n'êtes pas participant à cette conversation");
        }
        return toResponse(conversation, currentUser.userId());
    }

    @Transactional
    public ConversationResponse addParticipant(Long conversationId, ParticipantRequest request, AuthenticatedUser currentUser) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation introuvable : " + conversationId));

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, currentUser.userId())) {
            throw new ForbiddenAccessException("Seul un participant peut ajouter un autre membre");
        }

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, request.userId())) {
            Participant participant = Participant.builder()
                    .conversation(conversation)
                    .userId(request.userId())
                    .role(request.role())
                    .build();
            participantRepository.save(participant);
            conversation.getParticipants().add(participant);
        }
        return toResponse(conversation, currentUser.userId());
    }

    @Transactional
    public ConversationResponse deactivateConversation(Long conversationId, AuthenticatedUser currentUser) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation introuvable : " + conversationId));

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, currentUser.userId())) {
            throw new ForbiddenAccessException("Accès refusé pour désactiver cette conversation");
        }

        conversation.setActive(Boolean.FALSE);
        return toResponse(conversationRepository.save(conversation), currentUser.userId());
    }

    @Transactional
    public Conversation createSupportConversationFromEvent(TicketCreatedEvent event) {
        // Idempotence par eventId, tout en laissant les événements suivants mettre à jour l'agent.
        if (event.eventId() != null && processedEventRepository.existsById(event.eventId())) {
            return conversationRepository.findByTicketId(event.ticketId()).orElse(null);
        }
        Conversation conversation = conversationRepository.findByTicketId(event.ticketId())
                .orElseGet(() -> conversationRepository.save(Conversation.builder()
                        .type(TypeConversation.SUPPORT)
                        .ticketId(event.ticketId())
                        .active(Boolean.TRUE)
                        .build()));

        List<Participant> participants = participantRepository.findByConversation_Id(conversation.getId());
        if (participants.stream().noneMatch(p -> p.getUserId().equals(event.userId()))) {
            Participant client = Participant.builder()
                    .conversation(conversation)
                    .userId(event.userId())
                    .role(RoleParticipant.CLIENT)
                    .build();
            participantRepository.save(client);
            conversation.getParticipants().add(client);
        }

        if (event.agentId() != null && !event.agentId().equals(event.userId())) {
            List<Participant> previousAgents = participants.stream()
                    .filter(p -> p.getRole() == RoleParticipant.SUPPORT)
                    .filter(p -> !p.getUserId().equals(event.agentId()))
                    .toList();
            if (!previousAgents.isEmpty()) {
                conversation.getParticipants().removeAll(previousAgents);
            }
            boolean agentAlreadyAdded = participants.stream()
                    .anyMatch(p -> p.getUserId().equals(event.agentId()));
            if (!agentAlreadyAdded) {
                Participant agent = Participant.builder()
                        .conversation(conversation)
                        .userId(event.agentId())
                        .role(RoleParticipant.SUPPORT)
                        .build();
                participantRepository.save(agent);
                conversation.getParticipants().add(agent);
            }
        }

        if (event.eventId() != null) {
            processedEventRepository.save(ProcessedEvent.builder()
                    .eventId(event.eventId())
                    .processedAt(LocalDateTime.now())
                    .conversationId(conversation.getId())
                    .build());
        }
        return conversation;
    }

    private void validateConversationRules(ConversationRequest request, Long currentUserId) {
        if (request.otherParticipantId().equals(currentUserId)) {
            throw new IllegalArgumentException("Impossible de créer une conversation avec soi-même");
        }
        if (request.type() == TypeConversation.PRODUCT && (request.productId() == null || request.productId().isBlank())) {
            throw new IllegalArgumentException("productId est obligatoire pour une conversation PRODUCT");
        }
        if (request.type() == TypeConversation.SUPPORT && request.ticketId() == null) {
            throw new IllegalArgumentException("ticketId est obligatoire pour une conversation SUPPORT");
        }
    }

    private ConversationResponse toResponse(Conversation conversation, Long currentUserId) {
        List<ConversationResponse.ParticipantDTO> participants = conversation.getParticipants().stream()
                .map(p -> new ConversationResponse.ParticipantDTO(p.getId(), p.getUserId(), p.getRole()))
                .toList();
        long unread = messageRepository.countByConversationIdAndLuFalseAndSenderIdNot(conversation.getId(), currentUserId);
        return new ConversationResponse(
                conversation.getId(),
                conversation.getType(),
                conversation.getProductId(),
                conversation.getTicketId(),
                conversation.getDateCreation(),
                conversation.getActive(),
                participants,
                unread
        );
    }
}
