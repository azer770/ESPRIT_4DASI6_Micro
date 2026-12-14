package com.vendo.paniercommande.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "produit-service", url = "${produit.service.url}", primary = false)
public interface ProduitClient {

    @GetMapping("/api/produits/{id}")
    ProduitDTO getProduit(@PathVariable("id") Long id);
}
