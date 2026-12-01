package com.vendo.paniercommande.service;

import com.vendo.paniercommande.dto.CommandeDTO;
import com.vendo.paniercommande.dto.CommandeRequest;
import com.vendo.paniercommande.dto.UpdateCommandeRequest;
import com.vendo.paniercommande.dto.LigneCommandeDTO;
import com.vendo.paniercommande.entity.Commande;
import com.vendo.paniercommande.entity.LigneCommande;
import com.vendo.paniercommande.entity.LignePanier;
import com.vendo.paniercommande.entity.Panier;
import com.vendo.paniercommande.entity.StatutCommande;
import com.vendo.paniercommande.exception.BusinessException;
import com.vendo.paniercommande.exception.ResourceNotFoundException;
import com.vendo.paniercommande.repository.CommandeRepository;
import com.vendo.paniercommande.repository.PanierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final PanierRepository panierRepository;

    /** Transforme le panier de l'utilisateur en commande, puis vide le panier. */
    @Transactional
    public CommandeDTO passerCommande(Long userId, CommandeRequest req) {
        Panier panier = panierRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Le panier est vide"));

        if (panier.getLignes().isEmpty()) {
            throw new BusinessException("Le panier est vide");
        }

        Commande commande = new Commande();
        commande.setNumero("CMD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        commande.setUserId(userId);
        commande.setAdresseLivraison(req.getAdresseLivraison());
        commande.setModePaiement(req.getModePaiement());

        for (LignePanier lp : panier.getLignes()) {
            LigneCommande lc = new LigneCommande();
            lc.setProduitId(lp.getProduitId());
            lc.setNomProduit(lp.getNomProduit());
            lc.setPrixUnitaire(lp.getPrixUnitaire());
            lc.setQuantite(lp.getQuantite());
            commande.addLigne(lc);
        }
        commande.setMontantTotal(commande.calculerTotal());

        Commande saved = commandeRepository.save(commande);

        panier.getLignes().clear();
        panierRepository.save(panier);

        return toDTO(saved);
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
        List<Commande> enAttente = commandeRepository.findAll().stream()
                .filter(c -> c.getStatut() == StatutCommande.EN_ATTENTE)
                .toList();
        for (Commande c : enAttente) {
            c.setStatut(StatutCommande.CONFIRMEE);
        }
        commandeRepository.saveAll(enAttente);
        return toutesLesCommandes();
    }

    @Transactional
    public CommandeDTO annuler(Long id) {
        Commande c = trouver(id);
        if (c.getStatut() != StatutCommande.EN_ATTENTE && c.getStatut() != StatutCommande.CONFIRMEE) {
            throw new BusinessException("Cette commande ne peut plus etre annulee");
        }
        c.setStatut(StatutCommande.ANNULEE);
        return toDTO(commandeRepository.save(c));
    }

    @Transactional
    public CommandeDTO modifierCommande(Long id, UpdateCommandeRequest req) {
        Commande c = trouver(id);
        if (c.getStatut() == StatutCommande.LIVREE || c.getStatut() == StatutCommande.ANNULEE) {
            throw new BusinessException("Impossible de modifier une commande " + c.getStatut());
        }
        if (req.getAdresseLivraison() != null && !req.getAdresseLivraison().isBlank()) {
            c.setAdresseLivraison(req.getAdresseLivraison().trim());
        }
        if (req.getModePaiement() != null && !req.getModePaiement().isBlank()) {
            c.setModePaiement(req.getModePaiement().trim());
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

    private CommandeDTO toDTO(Commande c) {
        var lignes = c.getLignes().stream()
                .map(l -> new LigneCommandeDTO(l.getId(), l.getProduitId(), l.getNomProduit(),
                        l.getPrixUnitaire(), l.getQuantite(), l.getSousTotal()))
                .toList();
        return new CommandeDTO(c.getId(), c.getNumero(), c.getUserId(), c.getDateCommande(),
                c.getStatut(), c.getAdresseLivraison(), c.getModePaiement(),
                c.getMontantTotal(), lignes);
    }
}
