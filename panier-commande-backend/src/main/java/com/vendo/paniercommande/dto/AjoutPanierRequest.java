package com.vendo.paniercommande.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AjoutPanierRequest {

    @NotNull
    private Long produitId;

    @Min(1)
    private int quantite;
}
