package com.vendo.fidelite_service.client;

/**
 * DTO représentant la réponse du customer-service.
 * Les champs correspondent aux clés JSON retournées par ce service.
 */
public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email
) {}
