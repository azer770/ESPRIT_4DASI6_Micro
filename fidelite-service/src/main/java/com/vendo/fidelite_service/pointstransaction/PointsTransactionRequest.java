package com.vendo.fidelite_service.pointstransaction;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record PointsTransactionRequest(

        @NotNull(message = "type is required")
        TransactionType type,

        @Min(value = 1, message = "points must be >= 1")
        int points,

        String orderId,

        String description,

        LocalDateTime transactionDate,

        @NotNull(message = "accountId is required")
        Long accountId
) {}
