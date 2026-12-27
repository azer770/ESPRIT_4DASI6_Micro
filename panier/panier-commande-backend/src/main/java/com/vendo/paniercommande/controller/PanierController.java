package com.vendo.paniercommande.controller;

import com.vendo.paniercommande.dto.AjoutPanierRequest;
import com.vendo.paniercommande.dto.CouponRequest;
import com.vendo.paniercommande.dto.ModifQuantiteRequest;
import com.vendo.paniercommande.dto.PanierDTO;
import com.vendo.paniercommande.security.KeycloakJwtUtils;
import com.vendo.paniercommande.service.PanierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/panier")
@RequiredArgsConstructor
public class PanierController {

    private final PanierService panierService;

    @GetMapping("/me")
    public PanierDTO getMonPanier(Authentication auth) {
        return panierService.getPanier(KeycloakJwtUtils.resolveUserId(auth, 1L));
    }

    @PostMapping("/me/lignes")
    @ResponseStatus(HttpStatus.CREATED)
    public PanierDTO ajouterAuMonPanier(Authentication auth, @Valid @RequestBody AjoutPanierRequest req) {
        return panierService.ajouterProduit(KeycloakJwtUtils.resolveUserId(auth, 1L), req);
    }

    @PutMapping("/me/lignes/{ligneId}")
    public PanierDTO modifierQuantiteMonPanier(Authentication auth, @PathVariable Long ligneId,
                                                @Valid @RequestBody ModifQuantiteRequest req) {
        return panierService.modifierQuantite(KeycloakJwtUtils.resolveUserId(auth, 1L), ligneId, req.getQuantite());
    }

    @PatchMapping("/me/coupon")
    public PanierDTO appliquerCouponMonPanier(Authentication auth, @RequestBody(required = false) CouponRequest req) {
        String code = req != null ? req.getCodeCoupon() : null;
        return panierService.appliquerCoupon(KeycloakJwtUtils.resolveUserId(auth, 1L), code);
    }

    @DeleteMapping("/me/lignes/{ligneId}")
    public PanierDTO supprimerLigneMonPanier(Authentication auth, @PathVariable Long ligneId) {
        return panierService.supprimerLigne(KeycloakJwtUtils.resolveUserId(auth, 1L), ligneId);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void viderMonPanier(Authentication auth) {
        panierService.viderPanier(KeycloakJwtUtils.resolveUserId(auth, 1L));
    }

    @GetMapping("/{userId}")
    public PanierDTO getPanier(@PathVariable Long userId, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return panierService.getPanier(userId);
    }

    @PostMapping("/{userId}/lignes")
    @ResponseStatus(HttpStatus.CREATED)
    public PanierDTO ajouter(@PathVariable Long userId, @Valid @RequestBody AjoutPanierRequest req, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return panierService.ajouterProduit(userId, req);
    }

    @PutMapping("/{userId}/lignes/{ligneId}")
    public PanierDTO modifierQuantite(@PathVariable Long userId, @PathVariable Long ligneId,
                                      @Valid @RequestBody ModifQuantiteRequest req, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return panierService.modifierQuantite(userId, ligneId, req.getQuantite());
    }

    @PatchMapping("/{userId}/coupon")
    public PanierDTO appliquerCoupon(@PathVariable Long userId, @RequestBody(required = false) CouponRequest req, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        String code = req != null ? req.getCodeCoupon() : null;
        return panierService.appliquerCoupon(userId, code);
    }

    @DeleteMapping("/{userId}/lignes/{ligneId}")
    public PanierDTO supprimerLigne(@PathVariable Long userId, @PathVariable Long ligneId, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return panierService.supprimerLigne(userId, ligneId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vider(@PathVariable Long userId, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        panierService.viderPanier(userId);
    }
}
