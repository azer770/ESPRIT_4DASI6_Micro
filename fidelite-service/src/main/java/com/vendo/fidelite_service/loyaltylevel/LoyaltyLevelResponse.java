package com.vendo.fidelite_service.loyaltylevel;

public record LoyaltyLevelResponse(
        Long id,
        String name,
        int minPoints,
        int maxPoints,
        double rewardRate
) {}
