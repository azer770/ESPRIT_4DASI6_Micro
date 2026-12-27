package com.vendo.paniercommande.client;

import java.math.BigDecimal;

/** Champs alignes sur l'entite Produit du microservice CatalogueAvis. */
public record ProduitDTO(
        String idProduit,
        String nom,
        BigDecimal prix,
        Integer quantiteStock,
        Long vendeurId
) {}
