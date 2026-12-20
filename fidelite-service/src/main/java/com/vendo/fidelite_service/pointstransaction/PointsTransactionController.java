package com.vendo.fidelite_service.pointstransaction;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points-transactions")
@Tag(name = "Points Transactions", description = "Historique des transactions de points")
public class PointsTransactionController {

    private final PointsTransactionService service;

    public PointsTransactionController(PointsTransactionService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Enregistrer une transaction de points")
    public ResponseEntity<PointsTransactionResponse> create(@Valid @RequestBody PointsTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les transactions")
    public ResponseEntity<List<PointsTransactionResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une transaction par ID")
    public ResponseEntity<PointsTransactionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Lister les transactions d'un compte")
    public ResponseEntity<List<PointsTransactionResponse>> findByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(service.findByAccountId(accountId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une transaction")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
