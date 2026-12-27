package com.vendo.reclamation_service.category;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reclamation-categories")
@Tag(name = "Reclamation Categories", description = "Gestion des catégories de réclamations")
public class ReclamationCategoryController {

    private final ReclamationCategoryService service;

    public ReclamationCategoryController(ReclamationCategoryService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer une catégorie de réclamation")
    public ResponseEntity<ReclamationCategoryResponse> create(@Valid @RequestBody ReclamationCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les catégories de réclamations")
    public ResponseEntity<List<ReclamationCategoryResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/active")
    @Operation(summary = "Lister uniquement les catégories actives")
    public ResponseEntity<List<ReclamationCategoryResponse>> findActive() {
        return ResponseEntity.ok(service.findActive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une catégorie de réclamation par ID")
    public ResponseEntity<ReclamationCategoryResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une catégorie de réclamation")
    public ResponseEntity<ReclamationCategoryResponse> update(@PathVariable Long id,
                                                               @Valid @RequestBody ReclamationCategoryRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une catégorie de réclamation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
