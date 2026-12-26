package com.vendo.reclamation_service.reply;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reclamation-replies")
@Tag(name = "Reclamation Replies", description = "Gestion des réponses et commentaires de réclamations")
public class ReclamationReplyController {

    private final ReclamationReplyService service;

    public ReclamationReplyController(ReclamationReplyService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer une réponse à une réclamation")
    public ResponseEntity<ReclamationReplyResponse> create(@Valid @RequestBody ReclamationReplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les réponses")
    public ResponseEntity<List<ReclamationReplyResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une réponse par ID")
    public ResponseEntity<ReclamationReplyResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/reclamation/{reclamationId}")
    @Operation(summary = "Lister les réponses d'une réclamation")
    public ResponseEntity<List<ReclamationReplyResponse>> findByReclamationId(@PathVariable Long reclamationId) {
        return ResponseEntity.ok(service.findByReclamationId(reclamationId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une réponse")
    public ResponseEntity<ReclamationReplyResponse> update(@PathVariable Long id,
                                                           @Valid @RequestBody ReclamationReplyRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une réponse")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
