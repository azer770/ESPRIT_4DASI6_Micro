package com.esprit.livraison.controller;

import com.esprit.livraison.dto.*;
import com.esprit.livraison.entity.Livraison;
import com.esprit.livraison.entity.Paiement;
import com.esprit.livraison.enums.ModePaiement;
import com.esprit.livraison.service.LivraisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Livraisons & Paiements", description = "Gestion des livraisons et des paiements")
public class LivraisonController {

    private final LivraisonService service;

    // ---------------------------------------------------------
    // PAIEMENT
    // ---------------------------------------------------------

    @Operation(
        summary = "Initier un paiement",
        description = """
            Le service récupère automatiquement userId, montant et adresse depuis le service commande.
            
            **SUR_PLACE** : paiement EN_ATTENTE + livraison créée immédiatement.
            
            **EN_LIGNE** : paiement EN_ATTENTE + lien Konnect retourné. Appeler /verifier ensuite.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "SUR_PLACE : livraison créée / EN_LIGNE : lien de paiement retourné"),
        @ApiResponse(responseCode = "404", description = "Commande introuvable"),
        @ApiResponse(responseCode = "409", description = "Commande déjà traitée")
    })
    @PostMapping("/paiements")
    public ResponseEntity<?> payer(@Valid @RequestBody PaiementRequest req) {
        if (req.mode() == ModePaiement.SUR_PLACE) {
            Livraison l = service.payerSurPlace(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(l);
        } else {
            PaiementInitieResponse resp = service.initierPaiementEnLigne(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        }
    }

    @Operation(
        summary = "Confirmer un paiement en ligne",
        description = "Appelle Konnect pour vérifier le paiement. Si SUCCESS → crée la livraison et passe la commande à PAYEE."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paiement confirmé, livraison créée"),
        @ApiResponse(responseCode = "404", description = "Paiement introuvable"),
        @ApiResponse(responseCode = "409", description = "Paiement échoué ou déjà traité")
    })
    @GetMapping("/paiements/commande/{orderId}/verifier")
    public Livraison verifierPaiement(
            @Parameter(description = "ID de la commande") @PathVariable Long orderId) {
        return service.confirmerPaiementEnLigne(orderId);
    }

    @Operation(summary = "Récupérer un paiement par commande")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paiement trouvé"),
        @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    })
    @GetMapping("/paiements/commande/{orderId}")
    public Paiement getPaiement(
            @Parameter(description = "ID de la commande") @PathVariable Long orderId) {
        return service.trouverPaiementParCommande(orderId);
    }

    // ---------------------------------------------------------
    // LIVRAISON
    // ---------------------------------------------------------

    @Operation(summary = "Récupérer une livraison par ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Livraison trouvée"),
        @ApiResponse(responseCode = "404", description = "Livraison introuvable")
    })
    @GetMapping("/livraisons/{id}")
    public Livraison get(
            @Parameter(description = "ID de la livraison") @PathVariable Long id) {
        return service.trouver(id);
    }

    @Operation(summary = "Récupérer une livraison par commande")
    @GetMapping("/livraisons/commande/{orderId}")
    public Livraison getParCommande(
            @Parameter(description = "ID de la commande") @PathVariable Long orderId) {
        return service.trouverParCommande(orderId);
    }

    @Operation(summary = "Expédier une livraison", description = "Assigne un transporteur et passe la livraison à EXPEDIEE.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Livraison expédiée"),
        @ApiResponse(responseCode = "404", description = "Livraison ou transporteur introuvable"),
        @ApiResponse(responseCode = "409", description = "Statut incompatible")
    })
    @PutMapping("/livraisons/{id}/expedier")
    public Livraison expedier(
            @Parameter(description = "ID de la livraison") @PathVariable Long id,
            @Valid @RequestBody ExpedierRequest req) {
        return service.expedier(id, req.transporteurId(), req.poids());
    }

    @Operation(summary = "Changer le statut d'une livraison",
               description = "Statuts possibles : EN_PREPARATION, EXPEDIEE, EN_TRANSIT, LIVREE, ECHEC, ANNULEE")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
        @ApiResponse(responseCode = "404", description = "Livraison introuvable"),
        @ApiResponse(responseCode = "409", description = "Transition invalide")
    })
    @PutMapping("/livraisons/{id}/statut")
    public Livraison changerStatut(
            @Parameter(description = "ID de la livraison") @PathVariable Long id,
            @Valid @RequestBody ChangerStatutRequest req) {
        return service.changerStatut(id, req.statut(), req.commentaire());
    }

    // ---------------------------------------------------------
    // GESTION DES ERREURS
    // ---------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> notFound(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erreur", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erreur", e.getMessage()));
    }
}
