package com.esprit.livraison.controller;

import com.esprit.livraison.dto.*;
import com.esprit.livraison.entity.Livraison;
import com.esprit.livraison.entity.Paiement;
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

    @Operation(summary = "Créer un paiement", description = "Crée le paiement avec l'adresse ; le succès déclenche automatiquement la création de la livraison.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Livraison créée avec succès"),
        @ApiResponse(responseCode = "409", description = "Conflit de statut")
    })
    @PostMapping("/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    public Livraison payer(@Valid @RequestBody PaiementRequest req) {
        return service.payer(req);
    }

    @Operation(summary = "Récupérer un paiement par commande", description = "Retourne le paiement associé à une commande.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paiement trouvé"),
        @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    })
    @GetMapping("/paiements/commande/{orderId}")
    public Paiement getPaiement(
            @Parameter(description = "ID de la commande") @PathVariable Long orderId) {
        return service.trouverPaiementParCommande(orderId);
    }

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
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Livraison trouvée"),
        @ApiResponse(responseCode = "404", description = "Livraison introuvable")
    })
    @GetMapping("/livraisons/commande/{orderId}")
    public Livraison getParCommande(
            @Parameter(description = "ID de la commande") @PathVariable Long orderId) {
        return service.trouverParCommande(orderId);
    }

    @Operation(summary = "Expédier une livraison", description = "Assigne un transporteur et démarre l'expédition.")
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

    @Operation(summary = "Changer le statut d'une livraison")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
        @ApiResponse(responseCode = "404", description = "Livraison introuvable"),
        @ApiResponse(responseCode = "409", description = "Transition de statut invalide")
    })
    @PutMapping("/livraisons/{id}/statut")
    public Livraison changerStatut(
            @Parameter(description = "ID de la livraison") @PathVariable Long id,
            @Valid @RequestBody ChangerStatutRequest req) {
        return service.changerStatut(id, req.statut(), req.commentaire());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> notFound(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erreur", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erreur", e.getMessage()));
    }
}
