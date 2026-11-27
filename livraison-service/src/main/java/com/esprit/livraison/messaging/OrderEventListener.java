package com.esprit.livraison.messaging;

import com.esprit.livraison.config.RabbitConfig;
import com.esprit.livraison.event.OrderCancelledEvent;
import com.esprit.livraison.service.LivraisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final LivraisonService service;

    @RabbitListener(queues = RabbitConfig.Q_ORDER_CANCELLED)
    public void onOrderCancelled(OrderCancelledEvent e) {
        service.annuler(e.orderId());
    }
}
