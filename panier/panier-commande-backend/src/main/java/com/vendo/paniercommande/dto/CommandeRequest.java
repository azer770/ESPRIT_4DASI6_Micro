package com.vendo.paniercommande.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeRequest {

    @Valid
    @NotNull
    private AdresseDTO adresse;

    @Min(0)
    private Double remise;
}
