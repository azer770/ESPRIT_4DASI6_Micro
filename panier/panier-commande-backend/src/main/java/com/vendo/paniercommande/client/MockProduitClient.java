package com.vendo.paniercommande.client;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Actif uniquement avec le profil "standalone" : permet de tester le module
 * Panier/Commande sans le microservice Catalogue (ids "1" a "5").
 */
@Component
@Primary
@Profile("standalone")
public class MockProduitClient implements ProduitClient {

    @Override
    public ProduitDTO getProduit(String idProduit) {
        long num;
        try {
            num = Long.parseLong(idProduit);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Produit inconnu : " + idProduit);
        }
        if (num < 1 || num > 5) {
            throw new IllegalArgumentException("Produit inconnu : " + idProduit);
        }
        return new ProduitDTO(idProduit, "Produit test " + idProduit,
                BigDecimal.valueOf(10L * num), 100, null);
    }

    @Override
    public List<ProduitDTO> getProduitsVendeur(String authorization) {
        return List.of();
    }

    @Override
    public ProduitDTO ajouterStock(String idProduit, int quantite, String internalServiceKey) {
        ProduitDTO p = getProduit(idProduit);
        return new ProduitDTO(p.idProduit(), p.nom(), p.prix(), p.quantiteStock() + quantite, p.vendeurId());
    }
}
