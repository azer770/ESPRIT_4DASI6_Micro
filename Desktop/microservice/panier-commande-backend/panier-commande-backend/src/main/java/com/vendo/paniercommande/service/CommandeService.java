package com.vendo.paniercommande.service;

import com.vendo.paniercommande.dto.AdresseDTO;
import com.vendo.paniercommande.dto.CommandeDTO;
import com.vendo.paniercommande.dto.CommandeRequest;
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
import com.vendo.paniercommande.repository.CommandeRepository;
import com.vendo.paniercommande.repository.PanierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
        commande.setUserId(userId);
        commande.setAdresse(toAdresseEntity(req.getAdresse()));
        commande.setRemise(req.getRemise() != null ? Math.max(0.0, req.getRemise()) : 0.0);

        for (LignePanier lp : panier.getLignes()) {
            LigneCommande lc = new LigneCommande();
            lc.setProduitId(lp.getProduitId());
            lc.setQuantite(lp.getQuantite());
            lc.setPrixUnitaire(lp.getPrixUnitaire());
            commande.addLigne(lc);
        }
        commande.setMontantTotal(commande.calculerTotal());

        Commande saved = commandeRepository.save(commande);

        panier.getLignes().clear();
        panier.setCodeCoupon(null);
        panier.setDateMaj(LocalDateTime.now());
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
        return toDTO(commandeRepository.save(c));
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
