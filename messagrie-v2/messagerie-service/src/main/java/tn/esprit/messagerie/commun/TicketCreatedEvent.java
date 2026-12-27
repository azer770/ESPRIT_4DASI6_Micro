package tn.esprit.messagerie.commun;

import java.io.Serializable;

public record TicketCreatedEvent(
    String eventId,
    Long ticketId,
    Long userId,
    Long agentId
) implements Serializable {}
