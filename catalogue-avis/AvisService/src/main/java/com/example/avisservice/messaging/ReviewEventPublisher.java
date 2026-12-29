package com.example.avisservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    /** Message : produitId|moyenne|nombreAvis */
    public void reviewChanged(String produitId, double moyenne, int nombreAvis) {
        String message = produitId + "|" + moyenne + "|" + nombreAvis;
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.AVIS_EXCHANGE, RabbitConfig.REVIEW_CHANGED_KEY, message);
        } catch (AmqpException e) {
            log.warn("ReviewChanged non publié ({}) : {}", message, e.getMessage());
        }
    }
}
