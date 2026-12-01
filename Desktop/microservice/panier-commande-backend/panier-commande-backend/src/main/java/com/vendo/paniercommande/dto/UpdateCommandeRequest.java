package com.vendo.paniercommande.dto;

import com.vendo.paniercommande.entity.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommandeRequest {

    private String adresseLivraison;
    private String modePaiement;
    private StatutCommande statut;
}
