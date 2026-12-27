package com.vendo.fidelite_service.pointstransaction;

import java.time.LocalDateTime;

public record PointsTransactionResponse(
        Long id,
        TransactionType type,
        int points,
        String orderId,
        String description,
        LocalDateTime transactionDate,
        Long accountId
) {}
