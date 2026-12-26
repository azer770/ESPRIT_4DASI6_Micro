package com.esprit.livraison.entity;

import com.esprit.livraison.enums.StatutLivraison;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Livraison = ancienne Livraison + Expedition fusionnées. L'adresse est portée par le Paiement. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Livraison {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;
    private Long userId;

    @Enumerated(EnumType.STRING)
    private StatutLivraison statut;
    private LocalDate dateEstimee;
    private LocalDate dateLivraison;

    // --- ancienne Expedition ---
    private String numeroSuivi;
    private LocalDateTime dateExpedition;
    private Double poids;

    @ManyToOne
    @JoinColumn(name = "transporteur_id")
    private Transporteur transporteur;

    @OneToOne
    @JoinColumn(name = "paiement_id")
    private Paiement paiement;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "livraison_id")
    @Builder.Default
    private List<HistoriqueStatut> historique = new ArrayList<>();
}
