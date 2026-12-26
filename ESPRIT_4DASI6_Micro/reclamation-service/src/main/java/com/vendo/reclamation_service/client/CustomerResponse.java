package com.vendo.reclamation_service.client;

/**
 * DTO représentant la réponse du customer-service.
 */
public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email
) {}
