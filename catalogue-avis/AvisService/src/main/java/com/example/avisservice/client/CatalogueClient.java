package com.example.avisservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "catalogue-service" est le nom du Catalogue dans Eureka
@FeignClient(name = "catalogue-service", path = "/CatalogueService")
public interface CatalogueClient {

    @GetMapping("/produit/afficherProduit/{id}")
    ProduitDTO afficherProduit(@PathVariable("id") String id);
}
