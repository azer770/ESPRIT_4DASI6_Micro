package com.vendo.fidelite_service.loyaltyaccount;

import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevelResponse;

import java.time.LocalDateTime;

public record LoyaltyAccountResponse(
        Long id,
        Long customerId,
        int totalPoints,
        LoyaltyLevelResponse level,
        LocalDateTime createdAt
) {}
