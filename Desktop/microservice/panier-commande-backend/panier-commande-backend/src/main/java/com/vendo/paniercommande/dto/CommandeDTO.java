package com.vendo.paniercommande.dto;

import com.vendo.paniercommande.entity.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeDTO {
    private Long id;
    private String numero;
    private Long userId;
    private LocalDateTime dateCommande;
    private StatutCommande statut;
    private String adresseLivraison;
    private String modePaiement;
    private BigDecimal montantTotal;
    private List<LigneCommandeDTO> lignes = new ArrayList<>();
}
