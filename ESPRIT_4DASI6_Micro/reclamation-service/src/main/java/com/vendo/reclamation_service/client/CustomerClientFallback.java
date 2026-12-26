package com.vendo.reclamation_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CustomerClientFallback {

    private static final Logger log = LoggerFactory.getLogger(CustomerClientFallback.class);

    public CustomerResponse findById(Long id) {
        log.warn("customer-service indisponible pour customerId={}", id);
        return null;
    }
}
