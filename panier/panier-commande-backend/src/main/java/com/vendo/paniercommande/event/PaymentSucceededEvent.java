package com.vendo.paniercommande.event;

public record PaymentSucceededEvent(Long orderId, String reference) {}
