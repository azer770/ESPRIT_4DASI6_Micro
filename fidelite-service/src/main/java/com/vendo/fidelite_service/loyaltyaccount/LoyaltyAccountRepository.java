package com.vendo.fidelite_service.loyaltyaccount;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, Long> {

    boolean existsByCustomerId(Long customerId);

    Optional<LoyaltyAccount> findByCustomerId(Long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM LoyaltyAccount a WHERE a.customerId = :customerId")
    Optional<LoyaltyAccount> findByCustomerIdForUpdate(@Param("customerId") Long customerId);

    @Query("SELECT a FROM LoyaltyAccount a WHERE a.level.id = :levelId")
    List<LoyaltyAccount> findByLevelId(@Param("levelId") Long levelId);
}
