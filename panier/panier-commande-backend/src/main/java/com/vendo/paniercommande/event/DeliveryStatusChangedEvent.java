package com.vendo.paniercommande.event;

public record DeliveryStatusChangedEvent(Long orderId, Long userId, String statut) {}
