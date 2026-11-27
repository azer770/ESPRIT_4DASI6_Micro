package com.esprit.livraison.dto;

import com.esprit.livraison.enums.ModePaiement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaiementRequest(@NotNull Long orderId, @NotNull Long userId,
                              @Positive double montant, @NotNull ModePaiement mode,
                              @NotNull @Valid AdresseRequest adresse) {}
