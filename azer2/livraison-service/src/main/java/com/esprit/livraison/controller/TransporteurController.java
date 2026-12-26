package com.esprit.livraison.controller;

import com.esprit.livraison.entity.Transporteur;
import com.esprit.livraison.repository.TransporteurRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transporteurs")
@RequiredArgsConstructor
@Tag(name = "Transporteurs", description = "Gestion des transporteurs")
public class TransporteurController {

    private final TransporteurRepository repo;

    @Operation(summary = "Lister tous les transporteurs")
    @ApiResponse(responseCode = "200", description = "Liste des transporteurs")
    @GetMapping
    public List<Transporteur> liste() { return repo.findAll(); }

    @Operation(summary = "Créer un transporteur")
    @ApiResponse(responseCode = "201", description = "Transporteur créé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transporteur creer(@RequestBody Transporteur t) { t.setId(null); return repo.save(t); }
}
