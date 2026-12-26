package com.vendo.fidelite_service.pointstransaction;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccountService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points-transactions")
@Tag(name = "Points Transactions", description = "Historique des transactions de points")
public class PointsTransactionController {

    private final PointsTransactionService service;
    private final LoyaltyAccountService accountService;

    public PointsTransactionController(PointsTransactionService service, LoyaltyAccountService accountService) {
        this.service = service;
        this.accountService = accountService;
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
    public ResponseEntity<List<PointsTransactionResponse>> findByAccountId(@PathVariable Long accountId,
                                                                           @AuthenticationPrincipal Jwt jwt,
                                                                           Authentication authentication) {
        if (!isAdmin(authentication)) {
            Long userId = userId(jwt);
            if (userId == null || !userId.equals(accountService.findById(accountId).customerId())) {
                throw new AccessDeniedException("You can only view your own points history");
            }
        }
        return ResponseEntity.ok(service.findByAccountId(accountId));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long userId(Jwt jwt) {
        Object value = jwt.getClaim("userId");
        if (value instanceof Number number) return number.longValue();
        if (value instanceof String text) {
            try { return Long.parseLong(text); } catch (NumberFormatException ignored) { return null; }
        }
        return null;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une transaction")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
