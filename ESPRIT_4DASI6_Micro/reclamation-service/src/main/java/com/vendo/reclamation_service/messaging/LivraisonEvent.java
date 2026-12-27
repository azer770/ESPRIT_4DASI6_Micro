package com.vendo.reclamation_service.messaging;

import java.time.LocalDateTime;

/**
 * Événement reçu depuis livraison-service via RabbitMQ.
 * Publié quand une livraison échoue (routing key: livraison.echouee).
 */
public record LivraisonEvent(
        String livraisonId,
        String commandeId,
        Long customerId,
        String motif,
        LocalDateTime dateEvenement
) {}
