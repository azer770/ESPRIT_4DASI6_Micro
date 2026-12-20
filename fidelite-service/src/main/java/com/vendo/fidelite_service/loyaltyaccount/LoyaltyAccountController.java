package com.vendo.fidelite_service.loyaltyaccount;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-accounts")
@Tag(name = "Loyalty Accounts", description = "Gestion des comptes de fidélité")
public class LoyaltyAccountController {

    private final LoyaltyAccountService service;

    public LoyaltyAccountController(LoyaltyAccountService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer un compte de fidélité")
    public ResponseEntity<LoyaltyAccountResponse> create(@Valid @RequestBody LoyaltyAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister tous les comptes de fidélité")
    public ResponseEntity<List<LoyaltyAccountResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un compte de fidélité par ID")
    public ResponseEntity<LoyaltyAccountResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Obtenir un compte de fidélité par customerId")
    public ResponseEntity<LoyaltyAccountResponse> findByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.findByCustomerId(customerId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un compte de fidélité")
    public ResponseEntity<LoyaltyAccountResponse> update(@PathVariable Long id,
                                                          @Valid @RequestBody LoyaltyAccountRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un compte de fidélité")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
