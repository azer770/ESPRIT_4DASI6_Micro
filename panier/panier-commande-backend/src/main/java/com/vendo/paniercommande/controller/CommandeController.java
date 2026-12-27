package com.vendo.paniercommande.controller;

import com.vendo.paniercommande.dto.CommandeDTO;
import com.vendo.paniercommande.dto.CommandeRequest;
import com.vendo.paniercommande.dto.GainProduitDTO;
import com.vendo.paniercommande.dto.UpdateCommandeRequest;
import com.vendo.paniercommande.entity.StatutCommande;
import com.vendo.paniercommande.security.KeycloakJwtUtils;
import com.vendo.paniercommande.service.CommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
public class CommandeController {

    private final CommandeService commandeService;

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDTO passerMoi(Authentication auth, @Valid @RequestBody CommandeRequest req) {
        return commandeService.passerCommande(KeycloakJwtUtils.resolveUserId(auth, 1L), req);
    }

    @GetMapping("/me")
    public List<CommandeDTO> mesCommandes(Authentication auth) {
        return commandeService.commandesDeLUtilisateur(KeycloakJwtUtils.resolveUserId(auth, 1L));
    }

    @GetMapping("/vendeur/gains")
    public List<GainProduitDTO> gainsVendeur(Authentication auth,
                                              @RequestHeader("Authorization") String authorization) {
        boolean autorise = auth != null && auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_VENDEUR")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
        if (!autorise) throw new AccessDeniedException("Accès réservé au vendeur.");
        Long vendeurId = KeycloakJwtUtils.extractUserId(auth);
        if (vendeurId == null) throw new AccessDeniedException("Claim userId manquant dans le token Keycloak");
        return commandeService.gainsPourVendeur(vendeurId, authorization);
    }

    @PostMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDTO passer(@PathVariable Long userId, @Valid @RequestBody CommandeRequest req, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return commandeService.passerCommande(userId, req);
    }

    @GetMapping("/user/{userId}")
    public List<CommandeDTO> parUtilisateur(@PathVariable Long userId, Authentication auth) {
        KeycloakJwtUtils.verifyUserAccess(auth, userId);
        return commandeService.commandesDeLUtilisateur(userId);
    }

    /** Cote admin */
    @GetMapping
    public List<CommandeDTO> toutes() {
        return commandeService.toutesLesCommandes();
    }

    @GetMapping("/{id}")
    public CommandeDTO detail(@PathVariable Long id) {
        return commandeService.getCommande(id);
    }

    @PatchMapping("/{id}/statut")
    public CommandeDTO statut(@PathVariable Long id, @RequestParam StatutCommande statut) {
        return commandeService.changerStatut(id, statut);
    }

    @PatchMapping("/valider-toutes")
    public List<CommandeDTO> validerToutes() {
        return commandeService.validerToutes();
    }

    @PatchMapping("/{id}/annuler")
    public CommandeDTO annuler(@PathVariable Long id) {
        return commandeService.annuler(id);
    }

    @PutMapping("/{id}")
    public CommandeDTO modifier(@PathVariable Long id, @Valid @RequestBody UpdateCommandeRequest req) {
        return commandeService.modifierCommande(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        commandeService.supprimerCommande(id);
    }
}
