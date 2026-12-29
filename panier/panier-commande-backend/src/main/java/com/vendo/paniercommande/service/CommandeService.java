package com.vendo.paniercommande.service;

import com.vendo.paniercommande.client.ProduitClient;
import com.vendo.paniercommande.client.ProduitDTO;
import com.vendo.paniercommande.dto.AdresseDTO;
import com.vendo.paniercommande.dto.CommandeDTO;
import com.vendo.paniercommande.dto.CommandeRequest;
import com.vendo.paniercommande.dto.GainProduitDTO;
import com.vendo.paniercommande.dto.LigneCommandeDTO;
import com.vendo.paniercommande.dto.UpdateCommandeRequest;
import com.vendo.paniercommande.entity.Adresse;
import com.vendo.paniercommande.entity.Commande;
import com.vendo.paniercommande.entity.LigneCommande;
import com.vendo.paniercommande.entity.LignePanier;
import com.vendo.paniercommande.entity.Panier;
import com.vendo.paniercommande.entity.StatutCommande;
import com.vendo.paniercommande.exception.BusinessException;
import com.vendo.paniercommande.exception.ResourceNotFoundException;
import com.vendo.paniercommande.messaging.CommandeEventPublisher;
import com.vendo.paniercommande.repository.CommandeRepository;
import com.vendo.paniercommande.repository.PanierRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final PanierRepository panierRepository;
    private final ProduitClient produitClient;
    private final CommandeEventPublisher eventPublisher;

    @Value("${catalogue.internal.service.key:}")
    private String catalogueInternalServiceKey;

    /** Transforme le panier de l'utilisateur en commande, decremente le stock Catalogue, puis vide le panier. */
    @Transactional
    public CommandeDTO passerCommande(Long userId, CommandeRequest req) {
        Panier panier = panierRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Le panier est vide"));

        if (panier.getLignes().isEmpty()) {
            throw new BusinessException("Le panier est vide");
        }

        Commande commande = new Commande();
        commande.setUserId(userId);
        commande.setAdresse(toAdresseEntity(req.getAdresse()));
        commande.setRemise(req.getRemise() != null ? Math.max(0.0, req.getRemise()) : 0.0);

        List<LignePanier> decremented = new ArrayList<>();
        try {
            for (LignePanier lp : panier.getLignes()) {
                ProduitDTO produit = produitClient.getProduit(lp.getProduitId());
                if (produit.quantiteStock() != null && lp.getQuantite() > produit.quantiteStock()) {
                    throw new BusinessException("Stock insuffisant pour le produit " + lp.getProduitId()
                            + " (disponible : " + produit.quantiteStock() + ")");
                }
                produitClient.ajouterStock(lp.getProduitId(), -lp.getQuantite(), catalogueInternalServiceKey);
                decremented.add(lp);

                LigneCommande lc = new LigneCommande();
                lc.setProduitId(lp.getProduitId());
                lc.setQuantite(lp.getQuantite());
                lc.setPrixUnitaire(produit.prix() != null ? produit.prix().doubleValue() : lp.getPrixUnitaire());
                commande.addLigne(lc);
            }
        } catch (FeignException.NotFound | IllegalArgumentException e) {
            restaurerStockPanier(decremented);
            throw new ResourceNotFoundException("Produit introuvable lors de la commande : " + e.getMessage());
        } catch (FeignException.BadRequest e) {
            restaurerStockPanier(decremented);
            throw new BusinessException("Stock insuffisant dans Catalogue");
        } catch (FeignException e) {
            restaurerStockPanier(decremented);
            throw new BusinessException("Impossible de contacter Catalogue : " + e.getMessage());
        } catch (RuntimeException e) {
            restaurerStockPanier(decremented);
            throw e;
        }

        commande.setMontantTotal(commande.calculerTotal());

        Commande saved = commandeRepository.save(commande);

        panier.getLignes().clear();
        panier.setCodeCoupon(null);
        panier.setDateMaj(LocalDateTime.now());
        panierRepository.save(panier);

        return toDTO(saved);
    }

    private void restaurerStockPanier(List<LignePanier> lignes) {
        for (LignePanier lp : lignes) {
            try {
                produitClient.ajouterStock(lp.getProduitId(), lp.getQuantite(), catalogueInternalServiceKey);
            } catch (Exception ex) {
                log.warn("Echec compensation stock pour produit {} : {}", lp.getProduitId(), ex.getMessage());
            }
        }
    }

    @Transactional(readOnly = true)
    public List<CommandeDTO> commandesDeLUtilisateur(Long userId) {
        return commandeRepository.findByUserIdOrderByDateCommandeDesc(userId)
                .stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CommandeDTO> toutesLesCommandes() {
        return commandeRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<GainProduitDTO> gainsPourProduits(Set<String> produitIds) {
        if (produitIds == null || produitIds.isEmpty()) return List.of();
        Map<String, long[]> totaux = new HashMap<>();
        commandeRepository.findAll().stream()
                .filter(commande -> commande.getStatut() == StatutCommande.PAYEE
                        || commande.getStatut() == StatutCommande.EXPEDIEE
                        || commande.getStatut() == StatutCommande.LIVREE)
                .flatMap(commande -> commande.getLignes().stream())
                .filter(ligne -> produitIds.contains(ligne.getProduitId()))
                .forEach(ligne -> {
                    long[] total = totaux.computeIfAbsent(ligne.getProduitId(), ignored -> new long[2]);
                    total[0] += ligne.getQuantite();
                    total[1] += Math.round(ligne.getSousTotal() * 100.0);
                });
        return totaux.entrySet().stream()
                .map(entry -> new GainProduitDTO(entry.getKey(), entry.getValue()[0], entry.getValue()[1] / 100.0))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GainProduitDTO> gainsPourVendeur(Long vendeurId, String authorization) {
        Set<String> produitIds = produitClient.getProduitsVendeur(authorization).stream()
                .filter(produit -> vendeurId.equals(produit.vendeurId()))
                .map(ProduitDTO::idProduit)
                .collect(Collectors.toSet());
        return gainsPourProduits(produitIds);
    }

    @Transactional(readOnly = true)
    public CommandeDTO getCommande(Long id) {
        return toDTO(trouver(id));
    }

    @Transactional
    public CommandeDTO changerStatut(Long id, StatutCommande statut) {
        Commande c = trouver(id);
        if (c.getStatut() == StatutCommande.ANNULEE || c.getStatut() == StatutCommande.LIVREE) {
            throw new BusinessException("Impossible de modifier une commande " + c.getStatut());
        }
        c.setStatut(statut);
        return toDTO(commandeRepository.save(c));
    }

    @Transactional
    public List<CommandeDTO> validerToutes() {
        List<Commande> creees = commandeRepository.findAll().stream()
                .filter(c -> c.getStatut() == StatutCommande.CREEE)
                .toList();
        for (Commande c : creees) {
            c.setStatut(StatutCommande.PAYEE);
        }
        commandeRepository.saveAll(creees);
        return toutesLesCommandes();
    }

    @Transactional
    public CommandeDTO annuler(Long id) {
        Commande c = trouver(id);
        if (c.getStatut() != StatutCommande.CREEE && c.getStatut() != StatutCommande.PAYEE) {
            throw new BusinessException("Cette commande ne peut plus etre annulee");
        }
        c.setStatut(StatutCommande.ANNULEE);
        Commande saved = commandeRepository.save(c);

        for (LigneCommande lc : saved.getLignes()) {
            try {
                produitClient.ajouterStock(lc.getProduitId(), lc.getQuantite(), catalogueInternalServiceKey);
            } catch (Exception e) {
                log.warn("Impossible de restaurer le stock du produit {} apres annulation commande {} : {}",
                        lc.getProduitId(), id, e.getMessage());
            }
        }
        eventPublisher.orderCancelled(saved);
        return toDTO(saved);
    }

    @Transactional
    public void marquerPayee(Long orderId) {
        // Mise à jour conditionnelle atomique : un événement paiement concurrent ne
        // peut pas faire régresser une commande déjà passée à EXPEDIEE ou LIVREE.
        commandeRepository.changerStatutSiActuel(orderId, StatutCommande.CREEE, StatutCommande.PAYEE);
        commandeRepository.findById(orderId)
                .filter(c -> c.getStatut() == StatutCommande.PAYEE
                        || c.getStatut() == StatutCommande.EXPEDIEE
                        || c.getStatut() == StatutCommande.LIVREE)
                // Fidélité déduplique par commande, même si payment.succeeded est rejoué.
                .ifPresent(eventPublisher::orderConfirmed);
    }

    @Transactional
    public void synchroniserStatutLivraison(Long orderId, String statutLivraison) {
        if (statutLivraison == null) {
            return;
        }
        commandeRepository.findById(orderId).ifPresent(c -> {
            switch (statutLivraison) {
                case "EXPEDIEE" -> {
                    if (c.getStatut() == StatutCommande.CREEE || c.getStatut() == StatutCommande.PAYEE) {
                        c.setStatut(StatutCommande.EXPEDIEE);
                        commandeRepository.save(c);
                    }
                }
                case "LIVREE" -> {
                    if (c.getStatut() != StatutCommande.ANNULEE && c.getStatut() != StatutCommande.LIVREE) {
                        c.setStatut(StatutCommande.LIVREE);
                        commandeRepository.save(c);
                    }
                }
                case "ANNULEE" -> {
                    if (c.getStatut() != StatutCommande.LIVREE && c.getStatut() != StatutCommande.ANNULEE) {
                        c.setStatut(StatutCommande.ANNULEE);
                        commandeRepository.save(c);
                    }
                }
                default -> { /* EN_PREPARATION, EN_TRANSIT, ECHEC : aucun changement direct */ }
            }
        });
    }

    @Transactional
    public CommandeDTO modifierCommande(Long id, UpdateCommandeRequest req) {
        Commande c = trouver(id);
        if (c.getStatut() == StatutCommande.LIVREE || c.getStatut() == StatutCommande.ANNULEE) {
            throw new BusinessException("Impossible de modifier une commande " + c.getStatut());
        }
        if (req.getAdresse() != null) {
            Adresse adresse = c.getAdresse() != null ? c.getAdresse() : new Adresse();
            adresse.setRue(req.getAdresse().getRue().trim());
            adresse.setVille(req.getAdresse().getVille().trim());
            adresse.setCodePostal(req.getAdresse().getCodePostal().trim());
            adresse.setTelephone(req.getAdresse().getTelephone().trim());
            c.setAdresse(adresse);
        }
        if (req.getRemise() != null) {
            c.setRemise(Math.max(0.0, req.getRemise()));
            c.setMontantTotal(c.calculerTotal());
        }
        if (req.getStatut() != null) {
            c.setStatut(req.getStatut());
        }
        return toDTO(commandeRepository.save(c));
    }

    @Transactional
    public void supprimerCommande(Long id) {
        Commande c = trouver(id);
        commandeRepository.delete(c);
    }

    private Commande trouver(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }

    private Adresse toAdresseEntity(AdresseDTO dto) {
        if (dto == null) {
            return null;
        }
        Adresse adresse = new Adresse();
        adresse.setRue(dto.getRue().trim());
        adresse.setVille(dto.getVille().trim());
        adresse.setCodePostal(dto.getCodePostal().trim());
        adresse.setTelephone(dto.getTelephone().trim());
        return adresse;
    }

    private AdresseDTO toAdresseDTO(Adresse a) {
        if (a == null) {
            return null;
        }
        return new AdresseDTO(a.getId(), a.getRue(), a.getVille(), a.getCodePostal(), a.getTelephone());
    }

    private CommandeDTO toDTO(Commande c) {
        var lignes = c.getLignes().stream()
                .map(l -> new LigneCommandeDTO(l.getId(), l.getProduitId(),
                        l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal()))
                .toList();
        return new CommandeDTO(c.getId(), c.getUserId(), c.getMontantTotal(), c.getRemise(),
                c.getStatut(), c.getDateCommande(), toAdresseDTO(c.getAdresse()), lignes);
    }
}
