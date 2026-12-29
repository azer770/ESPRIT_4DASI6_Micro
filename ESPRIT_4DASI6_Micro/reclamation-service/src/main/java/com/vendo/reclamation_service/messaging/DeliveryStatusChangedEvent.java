package com.vendo.reclamation_service.messaging;

/** Contract published by livraison-service on ecommerce.events/delivery.status.changed. */
public record DeliveryStatusChangedEvent(
        Long orderId,
        Long userId,
        String statut,
        Long deliveryId,
        String commentaire
) {}
