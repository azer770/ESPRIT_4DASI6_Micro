package com.vendo.paniercommande.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommandeDTO {
    private Long id;
    private String produitId;
    private int quantite;
    private double prixUnitaire;
    private double sousTotal;
}
