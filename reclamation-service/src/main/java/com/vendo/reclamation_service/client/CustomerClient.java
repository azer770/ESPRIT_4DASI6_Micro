package com.vendo.reclamation_service.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * Client HTTP déclaratif vers customer-service (@HttpExchange natif Spring Boot 4).
 */
@HttpExchange("/api/customers")
public interface CustomerClient {

    @GetExchange("/{id}")
    CustomerResponse findById(@PathVariable("id") Long id);
}
