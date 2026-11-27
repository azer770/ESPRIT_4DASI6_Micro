package com.esprit.livraison.dto;

import com.esprit.livraison.enums.StatutLivraison;
import jakarta.validation.constraints.NotNull;

public record ChangerStatutRequest(@NotNull StatutLivraison statut, String commentaire) {}
