package com.vendo.reclamation_service.reclamation;

import com.vendo.reclamation_service.reply.ReclamationReplyRequest;
import com.vendo.reclamation_service.reply.ReclamationReplyResponse;
import com.vendo.reclamation_service.reply.ReclamationReplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
@Tag(name = "Reclamations", description = "Gestion des réclamations client")
public class ReclamationController {

    private final ReclamationService service;
    private final ReclamationReplyService replyService;

    public ReclamationController(ReclamationService service,
                                 ReclamationReplyService replyService) {
        this.service = service;
        this.replyService = replyService;
    }

    @PostMapping
    @Operation(summary = "Créer une réclamation")
    public ResponseEntity<ReclamationResponse> create(@Valid @RequestBody ReclamationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    @Operation(summary = "Lister ou rechercher les réclamations avec filtres optionnels")
    public ResponseEntity<List<ReclamationResponse>> findAll(
            @RequestParam(required = false) ReclamationStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(service.findAll(status, priority, customerId, categoryId, orderId, keyword));
    }

    @GetMapping("/stats")
    @Operation(summary = "Obtenir les statistiques globales des réclamations")
    public ResponseEntity<ReclamationStatsResponse> getStats() {
        return ResponseEntity.ok(service.getStats());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une réclamation par ID")
    public ResponseEntity<ReclamationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Obtenir une réclamation par référence")
    public ResponseEntity<ReclamationResponse> findByReference(@PathVariable String reference) {
        return ResponseEntity.ok(service.findByReference(reference));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Lister les réclamations d'un client")
    public ResponseEntity<List<ReclamationResponse>> findByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.findByCustomerId(customerId));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Lister les réclamations liées à une commande")
    public ResponseEntity<List<ReclamationResponse>> findByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(service.findByOrderId(orderId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Lister les réclamations par statut")
    public ResponseEntity<List<ReclamationResponse>> findByStatus(@PathVariable ReclamationStatus status) {
        return ResponseEntity.ok(service.findByStatus(status));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une réclamation")
    public ResponseEntity<ReclamationResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody ReclamationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mettre à jour le statut d'une réclamation")
    public ResponseEntity<ReclamationResponse> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody ReclamationStatusUpdateRequest request) {
        return ResponseEntity.ok(service.updateStatus(id, request));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assigner un agent à une réclamation")
    public ResponseEntity<ReclamationResponse> assignAgent(@PathVariable Long id,
                                                           @Valid @RequestBody ReclamationAssignRequest request) {
        return ResponseEntity.ok(service.assignAgent(id, request));
    }

    @GetMapping("/{id}/replies")
    @Operation(summary = "Lister les réponses d'une réclamation")
    public ResponseEntity<List<ReclamationReplyResponse>> findReplies(@PathVariable Long id) {
        return ResponseEntity.ok(replyService.findByReclamationId(id));
    }

    @PostMapping("/{id}/replies")
    @Operation(summary = "Ajouter une réponse à une réclamation")
    public ResponseEntity<ReclamationReplyResponse> addReply(@PathVariable Long id,
                                                             @Valid @RequestBody ReclamationReplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(replyService.createForReclamation(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une réclamation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
