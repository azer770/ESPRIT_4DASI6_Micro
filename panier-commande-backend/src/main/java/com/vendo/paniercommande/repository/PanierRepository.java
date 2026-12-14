package com.vendo.paniercommande.repository;

import com.vendo.paniercommande.entity.Panier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PanierRepository extends JpaRepository<Panier, Long> {
    Optional<Panier> findByUserId(Long userId);
}
