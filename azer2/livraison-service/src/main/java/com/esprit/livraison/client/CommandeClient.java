package com.esprit.livraison.client;

import com.esprit.livraison.dto.CommandeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign vers le service panier-commande.
 * - getCommande()   : récupère les détails (userId, montant, adresse)
 * Les changements de statut sont transmis via RabbitMQ.
 */
@FeignClient(name = "panier-commande-service", url = "${commande.service.url:http://localhost:8082}")
public interface CommandeClient {

    @GetMapping("/api/commandes/{id}")
    CommandeDTO getCommande(@PathVariable("id") Long commandeId);

}
