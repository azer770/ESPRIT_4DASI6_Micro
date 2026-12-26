package com.esprit.livraison.service;

import com.esprit.livraison.client.CommandeClient;
import com.esprit.livraison.dto.CommandeDTO;
import com.esprit.livraison.dto.PaiementInitieResponse;
import com.esprit.livraison.dto.PaiementRequest;
import com.esprit.livraison.entity.*;
import com.esprit.livraison.enums.*;
import com.esprit.livraison.event.*;
import com.esprit.livraison.gateway.PaiementGateway;
import com.esprit.livraison.messaging.LivraisonEventPublisher;
import com.esprit.livraison.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LivraisonService {

    private static final Map<StatutLivraison, Set<StatutLivraison>> TRANSITIONS_AUTORISEES = Map.of(
            StatutLivraison.EN_PREPARATION, Set.of(
                    StatutLivraison.EXPEDIEE, StatutLivraison.EN_TRANSIT,
                    StatutLivraison.LIVREE, StatutLivraison.ECHEC, StatutLivraison.ANNULEE),
            StatutLivraison.EXPEDIEE, Set.of(
                    StatutLivraison.EN_TRANSIT, StatutLivraison.LIVREE,
                    StatutLivraison.ECHEC, StatutLivraison.ANNULEE),
            StatutLivraison.EN_TRANSIT, Set.of(
                    StatutLivraison.LIVREE, StatutLivraison.ECHEC, StatutLivraison.ANNULEE),
            StatutLivraison.ECHEC, Set.of(
                    StatutLivraison.EN_PREPARATION, StatutLivraison.EXPEDIEE,
                    StatutLivraison.EN_TRANSIT, StatutLivraison.LIVREE, StatutLivraison.ANNULEE),
            StatutLivraison.LIVREE, Set.of(),
            StatutLivraison.ANNULEE, Set.of()
    );

    private final LivraisonRepository livraisonRepo;
    private final PaiementRepository paiementRepo;
    private final TransporteurRepository transporteurRepo;
    private final LivraisonEventPublisher publisher;
    private final PaiementGateway paiementGateway;
    private final CommandeClient commandeClient;

    /**
     * Récupère la commande depuis le service commande via Feign,
     * puis bifurque selon le mode de paiement.
     */
    private CommandeDTO recupererCommande(Long orderId) {
        try {
            return commandeClient.getCommande(orderId);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Commande introuvable dans le service commande pour orderId=" + orderId + " : " + e.getMessage());
        }
    }

    // =========================================================
    // PAIEMENT SUR PLACE
    // Paiement EN_ATTENTE + livraison créée immédiatement.
    // Le paiement passe à PAYE quand la livraison est LIVREE.
    // =========================================================
    @Transactional
    public Livraison payerSurPlace(PaiementRequest req) {
        // Idempotence : si livraison déjà créée, on la retourne
        Optional<Livraison> existante = livraisonRepo.findByOrderId(req.orderId());
        if (existante.isPresent()) return existante.get();

        // Récupération des données depuis le service commande via Feign
        CommandeDTO commande = recupererCommande(req.orderId());

        Adresse adresse = buildAdresseFromCommande(commande);

        Paiement paiement = paiementRepo.save(Paiement.builder()
                .orderId(req.orderId())
                .userId(commande.userId())
                .montant(commande.montantTotal())
                .mode(ModePaiement.SUR_PLACE)
                .statut(StatutPaiement.EN_ATTENTE)
                .reference("COD-" + req.orderId())
                .datePaiement(LocalDateTime.now())
                .adresse(adresse)
                .build());

        Livraison l = creerLivraison(req.orderId(), commande.userId(), paiement,
                "Livraison créée — paiement à la livraison");

        publisher.deliveryStatusChanged(
                new DeliveryStatusChangedEvent(l.getOrderId(), l.getUserId(), l.getStatut()));

        log.info("[SUR_PLACE] Livraison {} créée pour commande {}", l.getId(), req.orderId());
        return l;
    }

    // =========================================================
    // PAIEMENT EN LIGNE — étape 1 : initiation
    // =========================================================
    @Transactional
    public PaiementInitieResponse initierPaiementEnLigne(PaiementRequest req) {
        Optional<Paiement> existant = paiementRepo.findByOrderId(req.orderId());
        if (existant.isPresent()) {
            Paiement p = existant.get();
            return new PaiementInitieResponse(p.getId(), p.getOrderId(),
                    p.getReference(), null,
                    "Paiement déjà initié — utilisez /verifier pour confirmer");
        }

        // Récupération des données depuis le service commande via Feign
        CommandeDTO commande = recupererCommande(req.orderId());

        Adresse adresse = buildAdresseFromCommande(commande);

        PaiementGateway.InitiationResult result = paiementGateway.initier(req.orderId(), commande.montantTotal());

        Paiement paiement = paiementRepo.save(Paiement.builder()
                .orderId(req.orderId())
                .userId(commande.userId())
                .montant(commande.montantTotal())
                .mode(ModePaiement.EN_LIGNE)
                .statut(StatutPaiement.EN_ATTENTE)
                .reference(result.reference())
                .datePaiement(LocalDateTime.now())
                .adresse(adresse)
                .build());

        log.info("[EN_LIGNE] Paiement {} initié pour commande {} — ref: {}",
                paiement.getId(), req.orderId(), result.reference());

        return new PaiementInitieResponse(
                paiement.getId(), paiement.getOrderId(),
                result.reference(), result.payUrl(),
                "Redirigez le client vers payUrl pour compléter le paiement");
    }

    // =========================================================
    // PAIEMENT EN LIGNE — étape 2 : vérification après retour
    // Si Konnect confirme SUCCESS → paiement PAYE + livraison créée.
    // Sinon → paiement ECHOUE.
    // =========================================================
    @Transactional(noRollbackFor = IllegalStateException.class)
    public Livraison confirmerPaiementEnLigne(Long orderId) {
        // Livraison déjà créée (appel en double) ?
        Optional<Livraison> existante = livraisonRepo.findByOrderId(orderId);
        if (existante.isPresent()) return existante.get();

        Paiement paiement = paiementRepo.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucun paiement en ligne initié pour la commande " + orderId));

        if (paiement.getMode() != ModePaiement.EN_LIGNE)
            throw new IllegalStateException("Cette commande utilise le mode SUR_PLACE, pas EN_LIGNE");

        if (paiement.getStatut() == StatutPaiement.PAYE)
            throw new IllegalStateException("Paiement déjà confirmé pour la commande " + orderId);

        // Vérification auprès de Konnect
        boolean succes = paiementGateway.verifier(paiement.getReference());

        if (!succes) {
            paiement.setStatut(StatutPaiement.ECHOUE);
            paiementRepo.save(paiement);
            publisher.paymentFailed(new PaymentFailedEvent(orderId, paiement.getReference(),
                    "Le paiement Konnect a échoué ou expiré"));
            log.warn("[EN_LIGNE] Paiement ECHOUE pour commande {}", orderId);
            throw new IllegalStateException("Le paiement Konnect a échoué ou expiré pour la commande " + orderId);
        }

        // Paiement confirmé
        paiement.setStatut(StatutPaiement.PAYE);
        paiement.setDatePaiement(LocalDateTime.now());
        paiementRepo.save(paiement);

        // Notifier le service commande → statut PAYEE
        try {
            commandeClient.changerStatut(orderId, "PAYEE");
        } catch (Exception e) {
            log.warn("[EN_LIGNE] Impossible de notifier le service commande pour orderId={}: {}", orderId, e.getMessage());
        }

        // Créer la livraison
        Livraison l = creerLivraison(orderId, paiement.getUserId(), paiement,
                "Livraison créée après paiement Konnect confirmé");

        publisher.paymentSucceeded(
                new PaymentSucceededEvent(paiement.getOrderId(), paiement.getReference()));
        publisher.deliveryStatusChanged(
                new DeliveryStatusChangedEvent(l.getOrderId(), l.getUserId(), l.getStatut()));

        log.info("[EN_LIGNE] Livraison {} créée pour commande {} après confirmation Konnect",
                l.getId(), orderId);
        return l;
    }

    // =========================================================
    // EXPÉDITION & CHANGEMENT DE STATUT
    // =========================================================
    @Transactional
    public Livraison expedier(Long id, Long transporteurId, double poids) {
        Livraison l = trouver(id);
        if (l.getStatut() != StatutLivraison.EN_PREPARATION)
            throw new IllegalStateException(
                    "Seule une livraison EN_PREPARATION peut être expédiée (statut actuel : " + l.getStatut() + ")");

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
        Livraison l = trouver(id);
        Livraison resultat = changerStatut(l, statut, commentaire);

        // SUR_PLACE : quand livrée, le paiement passe à PAYE et on notifie le service commande
        if (statut == StatutLivraison.LIVREE && l.getPaiement() != null) {
            Paiement p = l.getPaiement();
            if (p.getMode() == ModePaiement.SUR_PLACE && p.getStatut() == StatutPaiement.EN_ATTENTE) {
                p.setStatut(StatutPaiement.PAYE);
                p.setDatePaiement(LocalDateTime.now());
                paiementRepo.save(p);
                publisher.paymentSucceeded(new PaymentSucceededEvent(p.getOrderId(), p.getReference()));
                try {
                    commandeClient.changerStatut(p.getOrderId(), "PAYEE");
                } catch (Exception e) {
                    log.warn("[SUR_PLACE] Impossible de notifier le service commande pour orderId={}: {}",
                            p.getOrderId(), e.getMessage());
                }
                log.info("[SUR_PLACE] Paiement {} encaissé à la livraison pour commande {}",
                        p.getId(), p.getOrderId());
            }
        }
        return resultat;
    }

    // =========================================================
    // ANNULATION (depuis OrderCancelledEvent)
    // =========================================================
    @Transactional
    public void annuler(Long orderId) {
        livraisonRepo.findByOrderId(orderId).ifPresent(l -> {
            if (l.getStatut() == StatutLivraison.LIVREE || l.getStatut() == StatutLivraison.ANNULEE) return;
            if (l.getPaiement() != null && l.getPaiement().getStatut() == StatutPaiement.PAYE)
                l.getPaiement().setStatut(StatutPaiement.REMBOURSE);
            changerStatut(l, StatutLivraison.ANNULEE, "Commande annulée");
        });
    }

    // =========================================================
    // LECTURES
    // =========================================================
    public Livraison trouver(Long id) {
        return livraisonRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Livraison introuvable : " + id));
    }

    public Livraison trouverParCommande(Long orderId) {
        return livraisonRepo.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Livraison introuvable pour la commande " + orderId));
    }

    public Paiement trouverPaiementParCommande(Long orderId) {
        return paiementRepo.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paiement introuvable pour la commande " + orderId));
    }

    // =========================================================
    // HELPERS PRIVÉS
    // =========================================================
    private Livraison creerLivraison(Long orderId, Long userId, Paiement paiement, String commentaire) {
        Livraison l = Livraison.builder()
                .orderId(orderId)
                .userId(userId)
                .statut(StatutLivraison.EN_PREPARATION)
                .dateEstimee(LocalDate.now().plusDays(3))
                .paiement(paiement)
                .build();
        l.getHistorique().add(historique(StatutLivraison.EN_PREPARATION, commentaire));
        return livraisonRepo.save(l);
    }

    private Livraison changerStatut(Livraison l, StatutLivraison statut, String commentaire) {
        validerTransition(l.getStatut(), statut);
        l.setStatut(statut);
        if (statut == StatutLivraison.LIVREE) l.setDateLivraison(LocalDate.now());
        l.getHistorique().add(historique(statut, commentaire));
        livraisonRepo.save(l);
        publisher.deliveryStatusChanged(
                new DeliveryStatusChangedEvent(l.getOrderId(), l.getUserId(), statut));
        return l;
    }

    private void validerTransition(StatutLivraison actuel, StatutLivraison cible) {
        if (actuel == null) {
            return;
        }
        Set<StatutLivraison> autorises = TRANSITIONS_AUTORISEES.getOrDefault(actuel, Set.of());
        if (!autorises.contains(cible)) {
            throw new IllegalStateException(
                    "Transition de statut invalide : " + actuel + " -> " + cible);
        }
    }

    private Adresse buildAdresseFromCommande(CommandeDTO commande) {
        if (commande.adresse() == null)
            throw new IllegalArgumentException("La commande " + commande.id() + " n'a pas d'adresse de livraison");
        CommandeDTO.AdresseCommandeDTO a = commande.adresse();
        return Adresse.builder()
                .rue(a.rue())
                .ville(a.ville())
                .codePostal(a.codePostal())
                .telephone(a.telephone())
                .build();
    }

    private HistoriqueStatut historique(StatutLivraison s, String commentaire) {
        return HistoriqueStatut.builder()
                .statut(s).date(LocalDateTime.now()).commentaire(commentaire).build();
    }
}
