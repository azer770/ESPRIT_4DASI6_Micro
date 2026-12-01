package com.vendo.paniercommande.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModifQuantiteRequest {

    @Min(1)
    private int quantite;
}
