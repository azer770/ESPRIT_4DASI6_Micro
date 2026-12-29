package com.example.avisservice.Service;

import com.example.avisservice.client.CatalogueClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class VerificationProduit {
    private final CatalogueClient catalogueClient;

    /** 404 si le produit n'existe pas, 503 si le Catalogue ne répond pas. */
    public void verifierExistence(String idProduit) {
        try {
            catalogueClient.afficherProduit(idProduit);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + idProduit);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalogue indisponible");
        }
    }
}
