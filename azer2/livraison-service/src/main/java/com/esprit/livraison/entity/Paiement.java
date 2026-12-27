package com.esprit.livraison.entity;

import com.esprit.livraison.enums.ModePaiement;
import com.esprit.livraison.enums.StatutPaiement;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Paiement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;      // identifiant seulement : pas d'entité Commande
    private Long userId;       // identifiant seulement : pas d'entité Utilisateur

    private double montant;
    @Enumerated(EnumType.STRING)
    private ModePaiement mode;
    @Enumerated(EnumType.STRING)
    private StatutPaiement statut;
    private String reference;
    private LocalDateTime datePaiement;

    /** Adresse de livraison saisie au moment du paiement. */
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "adresse_id")
    private Adresse adresse;
}
