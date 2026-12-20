package com.vendo.fidelite_service.messaging;

import java.time.LocalDateTime;

/**
 * Événement reçu depuis livraison-service via RabbitMQ.
 * Publié quand une livraison est confirmée (colis remis au client).
 *
 * → Déclenche un EARN de points bonus dans le service Fidélité.
 */
public record LivraisonEvent(
        String livraisonId,
        String commandeId,
        Long customerId,
        LocalDateTime dateConfirmation
) {}
