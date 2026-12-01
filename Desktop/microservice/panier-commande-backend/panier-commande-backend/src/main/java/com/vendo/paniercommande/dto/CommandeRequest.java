package com.vendo.paniercommande.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeRequest {

    @NotBlank
    private String adresseLivraison;

    @NotBlank
    private String modePaiement;
}
