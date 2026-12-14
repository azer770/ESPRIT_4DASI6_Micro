package com.vendo.paniercommande.client;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Actif uniquement avec le profil "standalone" : permet de tester le module
 * Panier/Commande sans le microservice Produit (ids 1 a 5).
 */
@Component
@Primary
@Profile("standalone")
public class MockProduitClient implements ProduitClient {

    @Override
    public ProduitDTO getProduit(Long id) {
        if (id == null || id < 1 || id > 5) {
            throw new IllegalArgumentException("Produit inconnu : " + id);
        }
        return new ProduitDTO(id, "Produit test " + id, BigDecimal.valueOf(10L * id), 100);
    }
}
