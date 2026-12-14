package com.vendo.paniercommande.client;

import java.math.BigDecimal;

/** Adapter les champs a ceux renvoyes par le microservice Produit. */
public record ProduitDTO(Long id, String nom, BigDecimal prix, Integer stock) {}
