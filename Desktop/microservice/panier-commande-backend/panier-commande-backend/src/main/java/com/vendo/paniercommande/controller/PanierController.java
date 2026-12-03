package com.vendo.paniercommande.controller;

import com.vendo.paniercommande.dto.AjoutPanierRequest;
import com.vendo.paniercommande.dto.CouponRequest;
import com.vendo.paniercommande.dto.ModifQuantiteRequest;
import com.vendo.paniercommande.dto.PanierDTO;
import com.vendo.paniercommande.service.PanierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/panier/{userId}")
@RequiredArgsConstructor
public class PanierController {

    private final PanierService panierService;

    @GetMapping
    public PanierDTO getPanier(@PathVariable Long userId) {
        return panierService.getPanier(userId);
    }

    @PostMapping("/lignes")
    @ResponseStatus(HttpStatus.CREATED)
    public PanierDTO ajouter(@PathVariable Long userId, @Valid @RequestBody AjoutPanierRequest req) {
        return panierService.ajouterProduit(userId, req);
    }

    @PutMapping("/lignes/{ligneId}")
    public PanierDTO modifierQuantite(@PathVariable Long userId, @PathVariable Long ligneId,
                                      @Valid @RequestBody ModifQuantiteRequest req) {
        return panierService.modifierQuantite(userId, ligneId, req.getQuantite());
    }

    @PatchMapping("/coupon")
    public PanierDTO appliquerCoupon(@PathVariable Long userId, @RequestBody(required = false) CouponRequest req) {
        String code = req != null ? req.getCodeCoupon() : null;
        return panierService.appliquerCoupon(userId, code);
    }

    @DeleteMapping("/lignes/{ligneId}")
    public PanierDTO supprimerLigne(@PathVariable Long userId, @PathVariable Long ligneId) {
        return panierService.supprimerLigne(userId, ligneId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vider(@PathVariable Long userId) {
        panierService.viderPanier(userId);
    }
}
