package com.vendo.paniercommande.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PanierDTO {
    private Long id;
    private Long userId;
    private String codeCoupon;
    private LocalDateTime dateMaj;
    private List<LignePanierDTO> lignes = new ArrayList<>();
    private double total;
    private int nombreArticles;
}
