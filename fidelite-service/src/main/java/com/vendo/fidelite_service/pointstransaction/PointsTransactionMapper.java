package com.vendo.fidelite_service.pointstransaction;

import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccount;

public class PointsTransactionMapper {

    private PointsTransactionMapper() {}

    public static PointsTransaction toEntity(PointsTransactionRequest request, LoyaltyAccount account) {
        PointsTransaction tx = new PointsTransaction();
        tx.setType(request.type());
        tx.setPoints(request.points());
        tx.setOrderId(request.orderId());
        tx.setDescription(request.description());
        tx.setTransactionDate(request.transactionDate());
        tx.setAccount(account);
        return tx;
    }

    public static PointsTransactionResponse toResponse(PointsTransaction tx) {
        return new PointsTransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getPoints(),
                tx.getOrderId(),
                tx.getDescription(),
                tx.getTransactionDate(),
                tx.getAccount().getId()
        );
    }
}
