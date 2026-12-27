package com.vendo.paniercommande.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AjoutPanierRequest {

    @NotBlank
    private String produitId;

    @Min(1)
    private int quantite;
}
