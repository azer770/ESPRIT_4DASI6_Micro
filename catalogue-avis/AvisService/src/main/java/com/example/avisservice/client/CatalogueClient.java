package com.example.avisservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "CatalogueAvis" est le nom du Catalogue dans Eureka
@FeignClient(name = "CatalogueAvis", path = "/CatalogueAvis")
public interface CatalogueClient {

    @GetMapping("/produit/afficherProduit/{id}")
    ProduitDTO afficherProduit(@PathVariable("id") String id);
}
