package com.esprit.livraison.event;

/** À déplacer dans le module Commun. */
public record PaymentSucceededEvent(Long orderId, String reference) {}
