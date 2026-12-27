package com.vendo.paniercommande.event;

public record PaymentFailedEvent(Long orderId, String reference, String raison) {}
