package com.esprit.livraison.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO représentant une commande récupérée depuis le service panier-commande via Feign.
 * Ne sera pas persisté en base.
 */
public record CommandeDTO(
        Long id,
        Long userId,
        double montantTotal,
        double remise,
        String statut,
        LocalDateTime dateCommande,
        AdresseCommandeDTO adresse,
        List<LigneCommandeDTO> lignes
) {
    public record AdresseCommandeDTO(
            Long id,
            String rue,
            String ville,
            String codePostal,
            String telephone
    ) {}

    public record LigneCommandeDTO(
            Long id,
            String produitId,
            int quantite,
            double prixUnitaire,
            double sousTotal
    ) {}
}
