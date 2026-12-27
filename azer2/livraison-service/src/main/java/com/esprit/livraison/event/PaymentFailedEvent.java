package com.esprit.livraison.event;

/** À déplacer dans le module Commun. */
public record PaymentFailedEvent(Long orderId, String reference, String raison) {}
