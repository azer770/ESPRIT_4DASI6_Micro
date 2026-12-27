package com.vendo.paniercommande.repository;

import com.vendo.paniercommande.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByUserIdOrderByDateCommandeDesc(Long userId);
}
