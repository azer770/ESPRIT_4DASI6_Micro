package com.example.catalogueavis.Controllers;

import com.example.catalogueavis.Entities.Produit;
import com.example.catalogueavis.Service.IProduitService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/produit")
public class ProduitRestController {

    private final IProduitService produitService;

    @PostMapping("/ajouterProduit")
    Produit ajouterProduit(@RequestBody Produit produit) {
        return produitService.create(produit);
    }

    @GetMapping("/afficherProduit/{idProduit}")
    Produit afficherProduit(@PathVariable("idProduit") String id) {
        return produitService.getProduitById(id);
    }

    @GetMapping("/afficherListProduit")
    List<Produit> afficherListProduit() {
        return produitService.getAllProduit();
    }

    @PutMapping("/mettreAJourProduit/{idProduit}")
    Produit mettreAJourProduit(@RequestBody Produit produit, @PathVariable("idProduit") String id) {
        return produitService.updateProduit(produit, id);
    }

    @DeleteMapping("/supprimerProduit/{idProduit}")
    Produit supprimerProduit(@PathVariable("idProduit") String id) {
        return produitService.deleteProduit(id);
    }

    @GetMapping("/afficherProduitsParCategorie/{idCategorie}")
    List<Produit> afficherProduitsParCategorie(@PathVariable("idCategorie") String idCategorie) {
        return produitService.getProduitsByCategorie(idCategorie);
    }

    @GetMapping("/rechercherProduit")
    List<Produit> rechercherProduit(@RequestParam("nom") String nom) {
        return produitService.rechercherParNom(nom);
    }

    @GetMapping("/afficherProduitsStockFaible")
    List<Produit> afficherProduitsStockFaible() {
        return produitService.getProduitsStockFaible();
    }

    // quantite positive = entrée de stock, négative = sortie
    @PutMapping("/ajouterStock/{idProduit}")
    Produit ajouterStock(@PathVariable("idProduit") String id, @RequestParam("quantite") int quantite) {
        return produitService.ajouterStock(id, quantite);
    }
}
