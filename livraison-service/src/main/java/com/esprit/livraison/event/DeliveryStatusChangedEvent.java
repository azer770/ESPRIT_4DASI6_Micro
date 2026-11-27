package com.esprit.livraison.event;

import com.esprit.livraison.enums.StatutLivraison;

/** À déplacer dans le module Commun (avec l'enum StatutLivraison). */
public record DeliveryStatusChangedEvent(Long orderId, Long userId, StatutLivraison statut) {}
