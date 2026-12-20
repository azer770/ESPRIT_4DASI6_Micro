package com.vendo.reclamation_service.messaging;

import com.vendo.reclamation_service.config.RabbitMQConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Contrôleur de test uniquement.
 * Permet de simuler l'envoi d'événements RabbitMQ depuis Swagger
 * sans avoir besoin que commande-service ou livraison-service soient démarrés.
 */
@RestController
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

        return ResponseEntity.ok("Événement 'commande.annulee' envoyé pour commande " + commandeId);
    }

    @PostMapping("/livraison-echouee")
    @Operation(summary = "Simuler un échec de livraison (crée automatiquement une réclamation HIGH)")
    public ResponseEntity<String> simulerLivraisonEchouee(
            @RequestParam Long customerId,
            @RequestParam String commandeId,
            @RequestParam String livraisonId,
            @RequestParam(defaultValue = "Adresse introuvable") String motif) {

        LivraisonEvent event = new LivraisonEvent(
                livraisonId,
                commandeId,
                customerId,
                motif,
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_LIVRAISON,
                RabbitMQConfig.ROUTING_KEY_LIVRAISON_ECHOUEE,
                event
        );

        return ResponseEntity.ok("Événement 'livraison.echouee' envoyé pour livraison " + livraisonId);
    }
}
