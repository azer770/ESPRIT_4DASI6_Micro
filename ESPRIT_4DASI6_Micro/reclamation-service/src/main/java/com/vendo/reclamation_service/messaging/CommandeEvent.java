package com.vendo.reclamation_service.messaging;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Événement reçu depuis commande-service via RabbitMQ.
 */
public record CommandeEvent(
        String commandeId,
        Long customerId,
        BigDecimal montantTotal,
        String statut,
        LocalDateTime date
) {}
