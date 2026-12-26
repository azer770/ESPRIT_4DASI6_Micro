package com.vendo.fidelite_service.client;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;

/**
 * Contrôleur exposant l'appel synchrone HTTP Service Client vers customer-service.
 *
 * Permet de tester la communication synchrone depuis Swagger.
 * Si customer-service est indisponible, retourne 503.
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer (HTTP Client)", description = "Communication synchrone vers customer-service")
public class CustomerController {

    private final CustomerClient customerClient;
    private final CustomerClientFallback fallback;

    public CustomerController(CustomerClient customerClient,
                               CustomerClientFallback fallback) {
        this.customerClient = customerClient;
        this.fallback = fallback;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un client via customer-service (HTTP Service Client)")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        try {
            CustomerResponse customer = customerClient.findById(id);
            return ResponseEntity.ok(customer);
        } catch (Exception e) {
            // customer-service indisponible → fallback
            CustomerResponse result = fallback.findById(id);
            if (result == null) {
                return ResponseEntity.status(503).build();
            }
            return ResponseEntity.ok(result);
        }
    }
}
