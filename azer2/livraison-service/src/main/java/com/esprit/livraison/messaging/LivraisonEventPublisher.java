package com.esprit.livraison.messaging;

import com.esprit.livraison.config.RabbitConfig;
import com.esprit.livraison.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LivraisonEventPublisher {

    private final RabbitTemplate rabbit;

    public void paymentSucceeded(PaymentSucceededEvent e) {
        send(RabbitConfig.RK_PAYMENT_SUCCEEDED, e);
    }

    public void paymentFailed(PaymentFailedEvent e) {
        send(RabbitConfig.RK_PAYMENT_FAILED, e);
    }

    public void deliveryStatusChanged(DeliveryStatusChangedEvent e) {
        send(RabbitConfig.RK_DELIVERY_STATUS, e);
    }

    private void send(String routingKey, Object event) {
        try {
            rabbit.convertAndSend(RabbitConfig.EXCHANGE, routingKey, event);
        } catch (Exception ex) {
            log.warn("[RabbitMQ] Impossible de publier {} ({}) : {}",
                    event.getClass().getSimpleName(), routingKey, ex.getMessage());
        }
    }
}
