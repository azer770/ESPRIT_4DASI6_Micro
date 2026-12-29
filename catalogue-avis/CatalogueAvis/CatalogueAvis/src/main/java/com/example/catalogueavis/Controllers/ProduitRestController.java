package com.example.catalogueavis.Controllers;

import com.example.catalogueavis.Entities.Produit;
import com.example.catalogueavis.Service.IProduitService;
import com.example.catalogueavis.Service.ProduitDetail;
import com.example.catalogueavis.Service.ProduitDetailService;
import com.example.catalogueavis.security.KeycloakJwtUtils;
import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/produit")
public class ProduitRestController {

    private final IProduitService produitService;
    private final ProduitDetailService produitDetailService;

    @GetMapping("/detail/{idProduit}")
    ProduitDetail detail(@PathVariable("idProduit") String id) {
        return produitDetailService.detail(id);
    }

    @PostMapping("/ajouterProduit")
    Produit ajouterProduit(@RequestBody Produit produit, Authentication authentication) {
        if (hasRole(authentication, "VENDEUR")) {
            Long vendeurId = KeycloakJwtUtils.extractUserId(authentication);
            if (vendeurId == null) throw new AccessDeniedException("Claim userId manquant dans le token Keycloak");
            produit.setVendeurId(vendeurId);
        }
        return produitService.create(produit);
    }

    @GetMapping("/mesProduits")
    List<Produit> mesProduits(Authentication authentication) {
        Long vendeurId = KeycloakJwtUtils.extractUserId(authentication);
        if (vendeurId == null && hasRole(authentication, "VENDEUR")) {
            throw new AccessDeniedException("Claim userId manquant dans le token Keycloak");
        }
        return vendeurId == null ? List.of() : produitService.getProduitsByVendeur(vendeurId);
    }

    @PutMapping("/{idProduit}/rattacher")
    Produit rattacher(@PathVariable String idProduit, Authentication authentication) {
        Long vendeurId = KeycloakJwtUtils.extractUserId(authentication);
        if (!hasRole(authentication, "VENDEUR") || vendeurId == null) {
            throw new AccessDeniedException("Accès réservé au vendeur.");
        }
        return produitService.rattacherAuVendeur(idProduit, vendeurId);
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
    Produit mettreAJourProduit(@RequestBody Produit produit, @PathVariable("idProduit") String id, Authentication authentication) {
        verifierProprietaire(id, authentication);
        return produitService.updateProduit(produit, id);
    }

    @DeleteMapping("/supprimerProduit/{idProduit}")
    Produit supprimerProduit(@PathVariable("idProduit") String id, Authentication authentication) {
        verifierProprietaire(id, authentication);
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
    Produit ajouterStock(@PathVariable("idProduit") String id, @RequestParam("quantite") int quantite, Authentication authentication) {
        verifierProprietaire(id, authentication);
        return produitService.ajouterStock(id, quantite);
    }

    private void verifierProprietaire(String id, Authentication authentication) {
        if (hasRole(authentication, "ADMIN")) return;
        Produit produit = produitService.getProduitById(id);
        Long vendeurId = KeycloakJwtUtils.extractUserId(authentication);
        if (!hasRole(authentication, "VENDEUR") || vendeurId == null || !vendeurId.equals(produit.getVendeurId())) {
            throw new AccessDeniedException("Cet article n’appartient pas à ce vendeur.");
        }
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
    }
}
