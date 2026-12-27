package com.vendo.fidelite_service.loyaltylevel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LoyaltyLevelRepository extends JpaRepository<LoyaltyLevel, Long> {

    boolean existsByName(String name);

    Optional<LoyaltyLevel> findByName(String name);

    @Query("SELECT l FROM LoyaltyLevel l WHERE :points BETWEEN l.minPoints AND l.maxPoints")
    Optional<LoyaltyLevel> findByPoints(@Param("points") int points);
}
