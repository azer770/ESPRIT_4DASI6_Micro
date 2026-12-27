package com.vendo.fidelite_service.client;

import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * Client HTTP déclaratif vers customer-service.
 * Utilise @HttpExchange (natif Spring Boot 4) — même concept qu'OpenFeign.
 *
 * L'URL de base est configurée dans CustomerClientConfig via
 * lb://customer-service (résolution Eureka + load balancing).
 */
@HttpExchange("/api/customers")
public interface CustomerClient {

    @GetExchange("/{id}")
    CustomerResponse findById(@org.springframework.web.bind.annotation.PathVariable("id") Long id);
}
