package com.esprit.livraison.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ExpedierRequest(@NotNull Long transporteurId, @Positive double poids) {}
