package com.vendo.paniercommande.dto;

import com.vendo.paniercommande.entity.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeDTO {
    private Long id;
    private Long userId;
    private double montantTotal;
    private double remise;
    private StatutCommande statut;
    private LocalDateTime dateCommande;
    private AdresseDTO adresse;
    private List<LigneCommandeDTO> lignes = new ArrayList<>();
}
