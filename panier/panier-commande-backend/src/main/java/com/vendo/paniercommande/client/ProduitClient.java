package com.vendo.paniercommande.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "catalogue-service", url = "${catalogue.service.url:http://localhost:8081/CatalogueService}", primary = false)
public interface ProduitClient {

    @GetMapping("/produit/afficherProduit/{idProduit}")
    ProduitDTO getProduit(@PathVariable("idProduit") String idProduit);

    @GetMapping("/produit/mesProduits")
    List<ProduitDTO> getProduitsVendeur(@RequestHeader("Authorization") String authorization);

    /** quantite positive = entree de stock, negative = sortie de stock */
    @PutMapping("/produit/ajouterStock/{idProduit}")
    ProduitDTO ajouterStock(@PathVariable("idProduit") String idProduit,
                            @RequestParam("quantite") int quantite,
                            @RequestHeader("X-Internal-Service-Key") String internalServiceKey);
}
