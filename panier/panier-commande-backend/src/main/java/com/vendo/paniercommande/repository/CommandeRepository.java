package com.vendo.paniercommande.repository;

import com.vendo.paniercommande.entity.Commande;
import com.vendo.paniercommande.entity.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByUserIdOrderByDateCommandeDesc(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Commande c set c.statut = :cible where c.id = :id and c.statut = :attendu")
    int changerStatutSiActuel(@Param("id") Long id,
                              @Param("attendu") StatutCommande attendu,
                              @Param("cible") StatutCommande cible);
}
