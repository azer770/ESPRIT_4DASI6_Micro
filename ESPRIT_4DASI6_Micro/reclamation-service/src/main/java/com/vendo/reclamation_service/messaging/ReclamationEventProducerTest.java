package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.config.RabbitMQConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur de test uniquement.
 * Permet de simuler l'envoi d'événements RabbitMQ depuis Swagger
 * sans avoir besoin que commande-service ou livraison-service soient démarrés.
 */
@RestController
@Profile("simulation")
@RequestMapping("/api/test/events")
@Tag(name = "Test Events", description = "Simulation d'événements RabbitMQ pour tests")
public class ReclamationEventProducerTest {

    private final RabbitTemplate rabbitTemplate;

    public ReclamationEventProducerTest(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/commande-annulee")
    @Operation(summary = "Simuler une commande annulée (ajoute une note système aux réclamations liées)")
    public ResponseEntity<String> simulerCommandeAnnulee(
            @RequestParam Long commandeId) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ECOMMERCE,
                RabbitMQConfig.ROUTING_KEY_COMMANDE_ANNULEE,
                new OrderCancelledEvent(commandeId)
        );

        return ResponseEntity.ok("Événement 'order.cancelled' envoyé pour commande " + commandeId);
    }

    @PostMapping("/livraison-echouee")
    @Operation(summary = "Simuler un échec de livraison (crée automatiquement une réclamation HIGH)")
    public ResponseEntity<String> simulerLivraisonEchouee(
            @RequestParam Long customerId,
            @RequestParam Long commandeId,
            @RequestParam Long livraisonId,
            @RequestParam(defaultValue = "Adresse introuvable") String motif) {

        DeliveryStatusChangedEvent event = new DeliveryStatusChangedEvent(
                commandeId, customerId, "ECHEC", livraisonId, motif);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_ECOMMERCE,
                RabbitMQConfig.ROUTING_KEY_LIVRAISON_STATUS,
                event
        );

        return ResponseEntity.ok("Événement 'delivery.status.changed' (ECHEC) envoyé pour livraison " + livraisonId);
    }
}
