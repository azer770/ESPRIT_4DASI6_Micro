package com.esprit.livraison.gateway;

/**
 * Contrat commun pour les passerelles de paiement en ligne.
 * Deux implémentations : KonnectGateway (prod) et KonnectGatewayFake (standalone).
 */
public interface PaiementGateway {

    /**
     * Initie un paiement en ligne.
     * @return résultat contenant la référence et le lien de paiement
     */
    InitiationResult initier(long orderId, double montant);

    /**
     * Vérifie le résultat d'un paiement après retour du client.
     * @return true uniquement si le paiement est confirmé SUCCESS
     */
    boolean verifier(String reference);

    record InitiationResult(String reference, String payUrl) {}
}
