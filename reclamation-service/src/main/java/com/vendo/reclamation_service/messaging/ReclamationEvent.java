package com.vendo.reclamation_service.messaging;

import java.time.LocalDateTime;

/**
 * Événement émis par reclamation-service via RabbitMQ.
 * Routing keys:
 *   - reclamation.created
 *   - reclamation.status-updated
 *   - reclamation.resolved
 */
public record ReclamationEvent(
        Long reclamationId,
        String reference,
        Long customerId,
        String orderId,
        String status,
        String priority,
        String eventType,
        LocalDateTime timestamp
) {}
