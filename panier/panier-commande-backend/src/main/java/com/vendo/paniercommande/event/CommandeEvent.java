package com.vendo.paniercommande.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CommandeEvent(
        String commandeId,
        Long customerId,
        BigDecimal montantTotal,
        String statut,
        LocalDateTime date
) {}
