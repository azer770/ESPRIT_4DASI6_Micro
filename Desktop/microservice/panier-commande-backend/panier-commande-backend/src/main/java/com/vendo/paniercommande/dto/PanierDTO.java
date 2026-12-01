package com.vendo.paniercommande.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PanierDTO {
    private Long id;
    private Long userId;
    private List<LignePanierDTO> lignes = new ArrayList<>();
    private BigDecimal total;
    private int nombreArticles;
}
