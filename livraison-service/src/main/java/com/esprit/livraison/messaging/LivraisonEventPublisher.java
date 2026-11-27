package com.esprit.livraison.messaging;

import com.esprit.livraison.config.RabbitConfig;
import com.esprit.livraison.event.*;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LivraisonEventPublisher {

    private final RabbitTemplate rabbit;

    public void paymentSucceeded(PaymentSucceededEvent e) { rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_PAYMENT_SUCCEEDED, e); }
    public void deliveryStatusChanged(DeliveryStatusChangedEvent e) { rabbit.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_DELIVERY_STATUS, e); }
}
