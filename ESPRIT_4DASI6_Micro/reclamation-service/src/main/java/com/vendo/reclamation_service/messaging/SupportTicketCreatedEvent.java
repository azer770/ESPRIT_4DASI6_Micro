package com.vendo.reclamation_service.messaging;

import java.io.Serializable;

/** JSON contract consumed by messagerie-service to open a SUPPORT conversation. */
public record SupportTicketCreatedEvent(
        String eventId,
        Long ticketId,
        Long userId,
        Long agentId
) implements Serializable {}
