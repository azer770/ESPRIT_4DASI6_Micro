package com.esprit.livraison.dto;

import com.esprit.livraison.enums.ModePaiement;
import jakarta.validation.constraints.NotNull;

/**
 * Le client envoie uniquement l'orderId et le mode de paiement.
 * Le service livraison récupère userId, montant et adresse
 * directement depuis le service commande via Feign.
 */
public record PaiementRequest(
        @NotNull Long orderId,
        @NotNull ModePaiement mode   // SUR_PLACE ou EN_LIGNE
) {}
