package com.vendo.fidelite_service.loyaltylevel;

import jakarta.validation.constraints.*;

public record LoyaltyLevelRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 50, message = "Name must not exceed 50 characters")
        String name,

        @Min(value = 0, message = "minPoints must be >= 0")
        int minPoints,

        @Min(value = 1, message = "maxPoints must be >= 1")
        int maxPoints,

        @DecimalMin(value = "0.0", inclusive = false, message = "rewardRate must be > 0")
        @DecimalMax(value = "1.0", message = "rewardRate must be <= 1.0")
        double rewardRate
) {}
