package com.esprit.livraison.event;

import com.esprit.livraison.enums.StatutLivraison;

/** État logistique publié aux consommateurs métier. */
public record DeliveryStatusChangedEvent(
        Long orderId,
        Long userId,
        StatutLivraison statut,
        Long deliveryId,
        String commentaire
) {}
