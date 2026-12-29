package com.esprit.livraison.gateway;

import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fausse passerelle Konnect activée en profil "standalone".
 * Utilisée pour les démos sans connexion internet ni clés réelles.
 * - initier() retourne toujours un faux lien
 * - konnect.fake.success=false simule un refus de paiement.
 */
@Component
@Profile("standalone")
public class KonnectGatewayFake implements PaiementGateway {

    @Value("${konnect.fake.success:true}")
    private boolean success;

    @Override
    public InitiationResult initier(long orderId, double montant) {
        String ref = "FAKE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String payUrl = "http://localhost:8083/fake-pay?ref=" + ref;
        return new InitiationResult(ref, payUrl);
    }

    @Override
    public boolean verifier(String reference) {
        return success;
    }
}
