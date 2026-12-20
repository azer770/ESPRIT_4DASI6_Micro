package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.config.RabbitMQConfig;
import com.vendo.reclamation_service.reclamation.Reclamation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReclamationEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ReclamationEventProducer.class);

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
