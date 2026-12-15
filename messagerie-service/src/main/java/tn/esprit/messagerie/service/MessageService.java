package tn.esprit.messagerie.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.messagerie.dto.MessageRequest;
import tn.esprit.messagerie.dto.MessageResponse;
import tn.esprit.messagerie.entity.Conversation;
import tn.esprit.messagerie.entity.Message;
import tn.esprit.messagerie.exception.ForbiddenAccessException;
import tn.esprit.messagerie.exception.InactiveConversationException;
import tn.esprit.messagerie.exception.ResourceNotFoundException;
import tn.esprit.messagerie.repository.ConversationRepository;
import tn.esprit.messagerie.repository.MessageRepository;
import tn.esprit.messagerie.repository.ParticipantRepository;
import tn.esprit.messagerie.security.AuthenticatedUser;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ConversationRepository conversationRepository;
    private final ParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public MessageResponse sendMessage(Long conversationId, MessageRequest request, AuthenticatedUser currentUser) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation introuvable : " + conversationId));

        if (!Boolean.TRUE.equals(conversation.getActive())) {
            throw new InactiveConversationException("Envoi refusé : cette conversation est inactive");
        }

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, currentUser.userId())) {
            throw new ForbiddenAccessException("Envoi refusé : vous n'êtes pas participant");
        }

        Message message = Message.builder()
                .conversation(conversation)
                .senderId(currentUser.userId()) // Strictement extrait du JWT
                .contenu(request.contenu().trim())
                .lu(Boolean.FALSE)
                .build();

        Message saved = messageRepository.save(message);
        MessageResponse response = toResponse(saved);

        // Diffusion temps réel via STOMP WebSocket
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId, response);
        return response;
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessages(Long conversationId, Pageable pageable, AuthenticatedUser currentUser) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new ResourceNotFoundException("Conversation introuvable : " + conversationId);
        }
        if (!participantRepository.existsByConversationIdAndUserId(conversationId, currentUser.userId())) {
            throw new ForbiddenAccessException("Accès refusé à l'historique de cette conversation");
        }
        return messageRepository.findByConversationIdOrderByDateEnvoiAsc(conversationId, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public MessageResponse markAsRead(Long messageId, AuthenticatedUser currentUser) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message introuvable : " + messageId));

        Long convId = message.getConversation().getId();
        if (!participantRepository.existsByConversationIdAndUserId(convId, currentUser.userId())) {
            throw new ForbiddenAccessException("Accès refusé pour marquer ce message comme lu");
        }

        message.setLu(Boolean.TRUE);
        MessageResponse response = toResponse(messageRepository.save(message));
        messagingTemplate.convertAndSend("/topic/conversations/" + convId + "/read", response);
        return response;
    }

    private MessageResponse toResponse(Message m) {
        return new MessageResponse(
                m.getId(),
                m.getConversation().getId(),
                m.getContenu(),
                m.getSenderId(),
                m.getDateEnvoi(),
                m.getLu()
        );
    }
}
