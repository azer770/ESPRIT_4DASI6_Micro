package com.esprit.livraison.service;

import com.esprit.livraison.dto.PaiementRequest;
import com.esprit.livraison.entity.*;
import com.esprit.livraison.enums.*;
import com.esprit.livraison.event.*;
import com.esprit.livraison.messaging.LivraisonEventPublisher;
import com.esprit.livraison.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LivraisonService {

    private final LivraisonRepository livraisonRepo;
    private final PaiementRepository paiementRepo;
    private final TransporteurRepository transporteurRepo;
    private final LivraisonEventPublisher publisher;

    /**
     * Crée le paiement (avec l'adresse) ; le paiement réussi déclenche automatiquement la livraison.
     * Paiement simulé : il réussit toujours. Idempotent par orderId.
     */
    @Transactional
    public Livraison payer(PaiementRequest req) {
        Optional<Livraison> existante = livraisonRepo.findByOrderId(req.orderId());
        if (existante.isPresent()) return existante.get();

        Adresse adresse = Adresse.builder()
                .rue(req.adresse().rue()).ville(req.adresse().ville())
                .codePostal(req.adresse().codePostal()).telephone(req.adresse().telephone())
                .build();

        Paiement paiement = paiementRepo.save(Paiement.builder()
                .orderId(req.orderId()).userId(req.userId())
                .montant(req.montant()).mode(req.mode())
                .statut(StatutPaiement.PAYE)
                .reference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .datePaiement(LocalDateTime.now())
                .adresse(adresse)
                .build());

        // Paiement réussi => création de la livraison
        Livraison l = Livraison.builder()
                .orderId(req.orderId()).userId(req.userId())
                .statut(StatutLivraison.EN_PREPARATION)
                .dateEstimee(LocalDate.now().plusDays(3))
                .paiement(paiement)
                .build();
        l.getHistorique().add(historique(StatutLivraison.EN_PREPARATION, "Livraison créée après paiement"));
        livraisonRepo.save(l);

        publisher.paymentSucceeded(new PaymentSucceededEvent(paiement.getOrderId(), paiement.getReference()));
        publisher.deliveryStatusChanged(new DeliveryStatusChangedEvent(l.getOrderId(), l.getUserId(), l.getStatut()));
        return l;
    }

    @Transactional
    public Livraison expedier(Long id, Long transporteurId, double poids) {
        Livraison l = trouver(id);
        if (l.getStatut() != StatutLivraison.EN_PREPARATION)
            throw new IllegalStateException("Seule une livraison EN_PREPARATION peut être expédiée (statut actuel : " + l.getStatut() + ")");
        Transporteur t = transporteurRepo.findById(transporteurId)
                .orElseThrow(() -> new IllegalArgumentException("Transporteur introuvable : " + transporteurId));
        l.setTransporteur(t);
        l.setPoids(poids);
        l.setNumeroSuivi("SUI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        l.setDateExpedition(LocalDateTime.now());
        return changerStatut(l, StatutLivraison.EXPEDIEE, "Expédiée via " + t.getNom());
    }

    @Transactional
    public Livraison changerStatut(Long id, StatutLivraison statut, String commentaire) {
        return changerStatut(trouver(id), statut, commentaire);
    }

    private Livraison changerStatut(Livraison l, StatutLivraison statut, String commentaire) {
        l.setStatut(statut);
        if (statut == StatutLivraison.LIVREE) l.setDateLivraison(LocalDate.now());
        l.getHistorique().add(historique(statut, commentaire));
        livraisonRepo.save(l);
        publisher.deliveryStatusChanged(new DeliveryStatusChangedEvent(l.getOrderId(), l.getUserId(), statut));
        return l;
    }

    /** Réaction à OrderCancelled. */
    @Transactional
    public void annuler(Long orderId) {
        livraisonRepo.findByOrderId(orderId).ifPresent(l -> {
            if (l.getStatut() == StatutLivraison.LIVREE || l.getStatut() == StatutLivraison.ANNULEE) return;
            if (l.getPaiement() != null && l.getPaiement().getStatut() == StatutPaiement.PAYE)
                l.getPaiement().setStatut(StatutPaiement.REMBOURSE);
            changerStatut(l, StatutLivraison.ANNULEE, "Commande annulée");
        });
    }

    public Livraison trouver(Long id) {
        return livraisonRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Livraison introuvable : " + id));
    }

    public Livraison trouverParCommande(Long orderId) {
        return livraisonRepo.findByOrderId(orderId).orElseThrow(() -> new IllegalArgumentException("Livraison introuvable pour la commande " + orderId));
    }

    public Paiement trouverPaiementParCommande(Long orderId) {
        return paiementRepo.findByOrderId(orderId).orElseThrow(() -> new IllegalArgumentException("Paiement introuvable pour la commande " + orderId));
    }

    private HistoriqueStatut historique(StatutLivraison s, String commentaire) {
        return HistoriqueStatut.builder().statut(s).date(LocalDateTime.now()).commentaire(commentaire).build();
    }
}
