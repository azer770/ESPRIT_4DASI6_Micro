package com.vendo.reclamation_service.messaging;

/** Contract published by panier-commande on ecommerce.events/order.cancelled. */
public record OrderCancelledEvent(Long orderId) {}
