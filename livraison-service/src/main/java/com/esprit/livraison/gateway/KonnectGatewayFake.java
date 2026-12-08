package com.esprit.livraison.gateway;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fausse passerelle Konnect activée en profil "standalone".
 * Utilisée pour les démos sans connexion internet ni clés réelles.
 * - initier() retourne toujours un faux lien
 * - verifier() retourne toujours true (succès simulé)
 */
@Component
@Profile("standalone")
public class KonnectGatewayFake implements PaiementGateway {

    @Override
    public InitiationResult initier(long orderId, double montant) {
        String ref = "FAKE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String payUrl = "http://localhost:8083/fake-pay?ref=" + ref;
        return new InitiationResult(ref, payUrl);
    }

    @Override
    public boolean verifier(String reference) {
        // Simule toujours un paiement réussi
        return true;
    }
}
