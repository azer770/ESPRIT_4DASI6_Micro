package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.config.RabbitMQConfig;
import com.vendo.reclamation_service.reclamation.Reclamation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ReclamationEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ReclamationEventProducer.class);
    private static final Pattern SUPPORT_USER_ID = Pattern.compile("^(?:support)?(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final RabbitTemplate rabbitTemplate;

    public ReclamationEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(Reclamation reclamation) {
        publish(reclamation, "CREATED", RabbitMQConfig.ROUTING_KEY_RECLAMATION_CREATED);
    }

    public void publishStatusUpdated(Reclamation reclamation) {
        publish(reclamation, "STATUS_UPDATED", RabbitMQConfig.ROUTING_KEY_RECLAMATION_STATUS_UPDATED);
    }

    public void publishResolved(Reclamation reclamation) {
        publish(reclamation, "RESOLVED", RabbitMQConfig.ROUTING_KEY_RECLAMATION_RESOLVED);
    }

    /** Opens or updates the support conversation using the contract consumed by messagerie-service. */
    public void publishSupportTicket(Reclamation reclamation) {
        Long agentId = parseSupportUserId(reclamation.getAssignedAgent());
        if (agentId == null) {
            log.info("[RabbitMQ] Réclamation {} sans agent support Keycloak numérique; pas de conversation créée.",
                    reclamation.getReference());
            return;
        }

        SupportTicketCreatedEvent event = new SupportTicketCreatedEvent(
                UUID.randomUUID().toString(),
                reclamation.getId(),
                reclamation.getCustomerId(),
                agentId
        );
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_SUPPORT,
                    RabbitMQConfig.ROUTING_KEY_TICKET_CREATED,
                    event
            );
            log.info("[RabbitMQ] Conversation support demandée pour réclamation {} (client={}, agent={}).",
                    reclamation.getReference(), reclamation.getCustomerId(), agentId);
        } catch (AmqpException ex) {
            log.warn("[RabbitMQ] Impossible de demander la conversation support pour {} : {}",
                    reclamation.getReference(), ex.getMessage());
        }
    }

    private Long parseSupportUserId(String assignedAgent) {
        if (assignedAgent == null || assignedAgent.isBlank()) return null;
        String trimmed = assignedAgent.trim();
        if ("admin".equalsIgnoreCase(trimmed)) return 99L;
        Matcher matcher = SUPPORT_USER_ID.matcher(trimmed);
        if (!matcher.matches()) return null;
        try {
            return Long.valueOf(matcher.group(1));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void publish(Reclamation reclamation, String eventType, String routingKey) {
        ReclamationEvent event = new ReclamationEvent(
                reclamation.getId(),
                reclamation.getReference(),
                reclamation.getCustomerId(),
                reclamation.getOrderId(),
                reclamation.getStatus().name(),
                reclamation.getPriority().name(),
                eventType,
                LocalDateTime.now()
        );
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_RECLAMATION, routingKey, event);
            log.info("[RabbitMQ] Événement '{}' publié pour reclamation {}", routingKey, reclamation.getReference());
        } catch (AmqpException ex) {
            log.warn("[RabbitMQ] Impossible de publier '{}' pour reclamation {} : {}",
                    routingKey, reclamation.getReference(), ex.getMessage());
        }
    }
}
