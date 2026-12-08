package com.esprit.livraison.gateway;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Passerelle Konnect réelle, activée en profil "prod".
 * Flux :
 *   1. initier()   → POST /payments  → reçoit paymentRef + payUrl
 *   2. Le client paie sur payUrl (redirection navigateur)
 *   3. verifier()  → GET  /payments/{ref} → vérifie que payment.status == "SUCCESS"
 */
@Component
@Profile("prod")
@RequiredArgsConstructor
public class KonnectGateway implements PaiementGateway {

    @Value("${konnect.base-url}")
    private String baseUrl;

    @Value("${konnect.api-key}")
    private String apiKey;

    @Value("${konnect.wallet-id}")
    private String walletId;

    @Value("${konnect.return-url:http://localhost:8083/api/paiements/retour}")
    private String returnUrl;

    private final RestTemplate restTemplate;

    @Override
    public InitiationResult initier(long orderId, double montant) {
        HttpHeaders headers = buildHeaders();
        // Konnect attend le montant en millimes (1 DT = 1000 millimes)
        long montantMillimes = Math.round(montant * 1000);

        Map<String, Object> body = Map.of(
                "receiverWalletId", walletId,
                "token", "TND",
                "amount", montantMillimes,
                "type", "immediate",
                "description", "Paiement commande #" + orderId,
                "acceptedPaymentMethods", new String[]{"bank_card", "wallet", "e-DINAR"},
                "successUrl", returnUrl + "?orderId=" + orderId + "&status=success",
                "failUrl",    returnUrl + "?orderId=" + orderId + "&status=fail"
        );

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/payments",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
        );

        Map<?, ?> resp = response.getBody();
        String ref    = (String) resp.get("paymentRef");
        String payUrl = (String) resp.get("payUrl");
        return new InitiationResult(ref, payUrl);
    }

    @Override
    public boolean verifier(String reference) {
        HttpHeaders headers = buildHeaders();
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    baseUrl + "/payments/" + reference,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );
            Map<?, ?> payment = (Map<?, ?>) response.getBody().get("payment");
            return payment != null && "SUCCESS".equals(payment.get("status"));
        } catch (Exception e) {
            return false;
        }
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("x-api-key", apiKey);
        return h;
    }
}
