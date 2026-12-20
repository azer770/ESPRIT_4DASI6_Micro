package com.vendo.fidelite_service.messaging;

import com.vendo.fidelite_service.config.RabbitMQConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Contrôleur de test uniquement.
 *
 * Permet de simuler l'envoi d'événements RabbitMQ depuis Swagger
 * SANS avoir besoin que commande-service ou livraison-service soient démarrés.
 *
 * À supprimer ou désactiver en production.
 */
@RestController
@RequestMapping("/api/test/events")
@Tag(name = "Test Events", description = "Simulation d'événements RabbitMQ pour tests")
public class FideliteEventProducerTest {

    private final RabbitTemplate rabbitTemplate;

    public FideliteEventProducerTest(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/commande-confirmee")
    @Operation(summary = "Simuler une commande confirmée (EARN points)")
    public ResponseEntity<String> simulerCommandeConfirmee(
            @RequestParam Long customerId,
            @RequestParam String commandeId,
            @RequestParam BigDecimal montant) {

        CommandeEvent event = new CommandeEvent(
                commandeId,
                customerId,
                montant,
                "CONFIRMEE",
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_COMMANDE,
                RabbitMQConfig.ROUTING_KEY_COMMANDE_CONFIRMEE,
                event
        );

        return ResponseEntity.ok("Événement 'commande.confirmee' envoyé pour customer " + customerId);
    }

    @PostMapping("/commande-annulee")
    @Operation(summary = "Simuler une commande annulée (CANCEL points)")
    public ResponseEntity<String> simulerCommandeAnnulee(
            @RequestParam Long customerId,
            @RequestParam String commandeId,
            @RequestParam BigDecimal montant) {

        CommandeEvent event = new CommandeEvent(
                commandeId,
                customerId,
                montant,
                "ANNULEE",
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_COMMANDE,
                RabbitMQConfig.ROUTING_KEY_COMMANDE_ANNULEE,
                event
        );

        return ResponseEntity.ok("Événement 'commande.annulee' envoyé pour customer " + customerId);
    }

    @PostMapping("/livraison-confirmee")
    @Operation(summary = "Simuler une livraison confirmée (points bonus +50)")
    public ResponseEntity<String> simulerLivraisonConfirmee(
            @RequestParam Long customerId,
            @RequestParam String commandeId,
            @RequestParam String livraisonId) {

        LivraisonEvent event = new LivraisonEvent(
                livraisonId,
                commandeId,
                customerId,
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_LIVRAISON,
                RabbitMQConfig.ROUTING_KEY_LIVRAISON_CONFIRMEE,
                event
        );

        return ResponseEntity.ok("Événement 'livraison.confirmee' envoyé pour customer " + customerId);
    }
}
