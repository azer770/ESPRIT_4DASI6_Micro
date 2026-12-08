package com.vendo.paniercommande.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandeEventPublisher {

    // Même exchange et routing key que le service livraison attend
    private static final String EXCHANGE   = "ecommerce.events";
    private static final String RK_CANCEL  = "order.cancelled";

    private final RabbitTemplate rabbit;

    public void orderCancelled(Long orderId) {
        rabbit.convertAndSend(EXCHANGE, RK_CANCEL, new OrderCancelledEvent(orderId));
    }
}
