package com.vendo.paniercommande.messaging;

import com.vendo.paniercommande.config.RabbitConfig;
import com.vendo.paniercommande.event.DeliveryStatusChangedEvent;
import com.vendo.paniercommande.event.PaymentFailedEvent;
import com.vendo.paniercommande.event.PaymentSucceededEvent;
import com.vendo.paniercommande.service.CommandeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LivraisonEventListener {

    private final CommandeService commandeService;

    @RabbitListener(queues = RabbitConfig.Q_PAYMENT_SUCCEEDED)
    public void onPaymentSucceeded(PaymentSucceededEvent event) {
        log.info("[RabbitMQ] PaymentSucceededEvent recu pour commande {} (ref={})",
                event.orderId(), event.reference());
        commandeService.marquerPayee(event.orderId());
    }

    @RabbitListener(queues = RabbitConfig.Q_PAYMENT_FAILED)
    public void onPaymentFailed(PaymentFailedEvent event) {
        log.warn("[RabbitMQ] PaymentFailedEvent recu pour commande {} : {}",
                event.orderId(), event.raison());
    }

    @RabbitListener(queues = RabbitConfig.Q_DELIVERY_STATUS)
    public void onDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        log.info("[RabbitMQ] DeliveryStatusChangedEvent recu : commande={}, statut={}",
                event.orderId(), event.statut());
        commandeService.synchroniserStatutLivraison(event.orderId(), event.statut());
    }
}
