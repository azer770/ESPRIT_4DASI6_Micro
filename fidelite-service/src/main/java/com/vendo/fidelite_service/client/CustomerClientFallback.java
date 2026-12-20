package com.vendo.fidelite_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback manuel pour CustomerClient.
 * Utilisé par CustomerController quand customer-service est indisponible.
 */
@Component
public class CustomerClientFallback {

    private static final Logger log = LoggerFactory.getLogger(CustomerClientFallback.class);

    public CustomerResponse findById(Long id) {
        log.warn("customer-service indisponible pour customerId={}", id);
        return null;
    }
}
