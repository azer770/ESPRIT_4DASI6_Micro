package com.vendo.fidelite_service.pointstransaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, Long> {

    boolean existsByOrderIdAndDescription(String orderId, String description);

    @Query("SELECT t FROM PointsTransaction t WHERE t.account.id = :accountId ORDER BY t.transactionDate DESC")
    List<PointsTransaction> findByAccountId(@Param("accountId") Long accountId);

    @Query("SELECT t FROM PointsTransaction t WHERE t.type = :type ORDER BY t.transactionDate DESC")
    List<PointsTransaction> findByType(@Param("type") TransactionType type);

    @Query("SELECT COALESCE(SUM(t.points), 0) FROM PointsTransaction t WHERE t.account.id = :accountId AND t.type = 'EARN'")
    int sumEarnedPointsByAccountId(@Param("accountId") Long accountId);
}
