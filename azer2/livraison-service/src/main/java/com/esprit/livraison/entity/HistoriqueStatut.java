package com.esprit.livraison.entity;

import com.esprit.livraison.enums.StatutLivraison;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HistoriqueStatut {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private StatutLivraison statut;
    private LocalDateTime date;
    private String commentaire;
}
