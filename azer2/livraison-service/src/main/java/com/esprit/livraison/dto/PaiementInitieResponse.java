package com.esprit.livraison.dto;

/**
 * Réponse retournée pour un paiement EN_LIGNE initié.
 * Le client doit suivre le payUrl pour compléter le paiement sur Konnect.
 */
public record PaiementInitieResponse(
        Long paiementId,
        Long orderId,
        String reference,
        String payUrl,
        String message
) {}
