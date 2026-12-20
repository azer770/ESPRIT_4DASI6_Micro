package com.vendo.fidelite_service.messaging;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Événement reçu depuis commande-service via RabbitMQ.
 * Publié quand une commande est confirmée ou annulée.
 *
 * Le routing key détermine le type :
 *   - commande.confirmee → EARN des points
 *   - commande.annulee   → CANCEL des points
 */
public record CommandeEvent(
        String commandeId,
        Long customerId,
        BigDecimal montantTotal,
        String statut,          // "CONFIRMEE" ou "ANNULEE"
        LocalDateTime date
) {}
