package com.esprit.livraison.client;

import com.esprit.livraison.dto.CommandeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Client Feign vers le service panier-commande.
 * - getCommande()   : récupère les détails (userId, montant, adresse)
 * - changerStatut() : passe la commande à PAYEE après confirmation paiement
 */
@FeignClient(name = "panier-commande-service", url = "${commande.service.url:http://localhost:8082}")
public interface CommandeClient {

    @GetMapping("/api/commandes/{id}")
    CommandeDTO getCommande(@PathVariable("id") Long commandeId);

    @PatchMapping("/api/commandes/{id}/statut")
    void changerStatut(@PathVariable("id") Long commandeId,
                       @RequestParam("statut") String statut);
}
