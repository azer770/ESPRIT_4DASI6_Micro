package com.esprit.livraison.repository;

import com.esprit.livraison.entity.Livraison;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LivraisonRepository extends JpaRepository<Livraison, Long> {
    Optional<Livraison> findByOrderId(Long orderId);
}
