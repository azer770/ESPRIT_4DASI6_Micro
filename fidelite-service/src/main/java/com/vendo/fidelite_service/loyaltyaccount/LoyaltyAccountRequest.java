package com.vendo.fidelite_service.loyaltyaccount;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LoyaltyAccountRequest(

        @NotNull(message = "customerId is required")
        Long customerId,

        @Min(value = 0, message = "totalPoints must be >= 0")
        int totalPoints,

        Long levelId
) {}
