package com.vendo.paniercommande.dto;

import com.vendo.paniercommande.entity.StatutCommande;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommandeRequest {

    @Valid
    private AdresseDTO adresse;

    @Min(0)
    private Double remise;

    private StatutCommande statut;
}
