package com.esprit.livraison.dto;

import jakarta.validation.constraints.NotBlank;

public record AdresseRequest(@NotBlank String rue, @NotBlank String ville,
                             @NotBlank String codePostal, @NotBlank String telephone) {}
