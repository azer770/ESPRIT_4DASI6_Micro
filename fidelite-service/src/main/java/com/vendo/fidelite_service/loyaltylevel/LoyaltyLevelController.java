package com.vendo.fidelite_service.loyaltylevel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-levels")
@Tag(name = "Loyalty Levels", description = "Gestion des niveaux de fidélité")
public class LoyaltyLevelController {

    private final LoyaltyLevelService service;

    public LoyaltyLevelController(LoyaltyLevelService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un niveau de fidélité")
    public ResponseEntity<LoyaltyLevelResponse> create(@Valid @RequestBody LoyaltyLevelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister tous les niveaux de fidélité")
    public ResponseEntity<List<LoyaltyLevelResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un niveau de fidélité par ID")
    public ResponseEntity<LoyaltyLevelResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un niveau de fidélité")
    public ResponseEntity<LoyaltyLevelResponse> update(@PathVariable Long id,
                                                        @Valid @RequestBody LoyaltyLevelRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un niveau de fidélité")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
