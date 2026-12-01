package com.vendo.paniercommande.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommandeDTO {
    private Long id;
    private Long produitId;
    private String nomProduit;
    private BigDecimal prixUnitaire;
    private int quantite;
    private BigDecimal sousTotal;
}
