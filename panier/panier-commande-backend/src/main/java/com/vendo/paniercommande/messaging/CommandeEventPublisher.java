package com.vendo.paniercommande.messaging;

import com.vendo.paniercommande.config.RabbitConfig;
import com.vendo.paniercommande.event.OrderCancelledEvent;
import com.vendo.paniercommande.event.CommandeEvent;
import com.vendo.paniercommande.entity.Commande;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandeEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void orderConfirmed(Commande commande) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.RK_ORDER_CONFIRMED,
                    loyaltyEvent(commande, "CONFIRMEE"));
            log.info("[RabbitMQ] Order confirmed event publié pour commande {}", commande.getId());
        } catch (Exception e) {
            log.warn("[RabbitMQ] Impossible de publier l'événement de confirmation commande {} : {}",
                    commande.getId(), e.getMessage());
        }
    }

    public void orderCancelled(Commande commande) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_ORDER_CANCELLED,
                    new OrderCancelledEvent(commande.getId()));
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_ORDER_CANCELLED_POINTS,
                    loyaltyEvent(commande, "ANNULEE"));
            log.info("[RabbitMQ] OrderCancelledEvent publié pour commande {}", commande.getId());
        } catch (Exception e) {
            log.warn("[RabbitMQ] Impossible de publier OrderCancelledEvent pour commande {} : {}",
                    commande.getId(), e.getMessage());
        }
    }

    private CommandeEvent loyaltyEvent(Commande commande, String statut) {
        return new CommandeEvent(String.valueOf(commande.getId()), commande.getUserId(),
                BigDecimal.valueOf(commande.getMontantTotal()), statut, LocalDateTime.now());
    }
}
