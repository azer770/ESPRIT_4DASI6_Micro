package com.vendo.paniercommande.service;

import com.vendo.paniercommande.client.ProduitClient;
import com.vendo.paniercommande.client.ProduitDTO;
import com.vendo.paniercommande.dto.AjoutPanierRequest;
import com.vendo.paniercommande.dto.LignePanierDTO;
import com.vendo.paniercommande.dto.PanierDTO;
import com.vendo.paniercommande.entity.LignePanier;
import com.vendo.paniercommande.entity.Panier;
import com.vendo.paniercommande.exception.BusinessException;
import com.vendo.paniercommande.exception.ResourceNotFoundException;
import com.vendo.paniercommande.repository.PanierRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PanierService {

    private final PanierRepository panierRepository;
    private final ProduitClient produitClient;

    @Transactional
    public PanierDTO getPanier(Long userId) {
        return toDTO(getOrCreate(userId));
    }

    @Transactional
    public PanierDTO ajouterProduit(Long userId, AjoutPanierRequest req) {
        Panier panier = getOrCreate(userId);
        ProduitDTO produit = recupererProduit(req.getProduitId());

        LignePanier ligne = panier.getLignes().stream()
                .filter(l -> l.getProduitId().equals(req.getProduitId()))
                .findFirst().orElse(null);

        int nouvelleQuantite = req.getQuantite() + (ligne != null ? ligne.getQuantite() : 0);
        if (produit.quantiteStock() != null && nouvelleQuantite > produit.quantiteStock()) {
            throw new BusinessException("Stock insuffisant (disponible : " + produit.quantiteStock() + ")");
        }

        double prixUnitaire = produit.prix() != null ? produit.prix().doubleValue() : 0.0;
        String produitId = produit.idProduit() != null ? produit.idProduit() : req.getProduitId();

        if (ligne == null) {
            ligne = new LignePanier();
            ligne.setProduitId(produitId);
            ligne.setPrixUnitaire(prixUnitaire);
            ligne.setQuantite(req.getQuantite());
            panier.addLigne(ligne);
        } else {
            ligne.setQuantite(nouvelleQuantite);
            ligne.setPrixUnitaire(prixUnitaire);
        }

        return save(panier);
    }

    @Transactional
    public PanierDTO modifierQuantite(Long userId, Long ligneId, int quantite) {
        Panier panier = getOrCreate(userId);
        LignePanier ligne = trouverLigne(panier, ligneId);
        ProduitDTO produit = recupererProduit(ligne.getProduitId());
        if (produit.quantiteStock() != null && quantite > produit.quantiteStock()) {
            throw new BusinessException("Stock insuffisant (disponible : " + produit.quantiteStock() + ")");
        }
        if (produit.prix() != null) {
            ligne.setPrixUnitaire(produit.prix().doubleValue());
        }
        ligne.setQuantite(quantite);
        return save(panier);
    }

    private ProduitDTO recupererProduit(String produitId) {
        try {
            return produitClient.getProduit(produitId);
        } catch (FeignException.NotFound | IllegalArgumentException e) {
            throw new ResourceNotFoundException("Produit introuvable : " + produitId);
        } catch (FeignException e) {
            throw new BusinessException("Impossible de contacter CatalogueAvis : " + e.getMessage());
        }
    }

    @Transactional
    public PanierDTO appliquerCoupon(Long userId, String codeCoupon) {
        Panier panier = getOrCreate(userId);
        panier.setCodeCoupon(codeCoupon != null && !codeCoupon.isBlank() ? codeCoupon.trim() : null);
        return save(panier);
    }

    @Transactional
    public PanierDTO supprimerLigne(Long userId, Long ligneId) {
        Panier panier = getOrCreate(userId);
        LignePanier ligne = trouverLigne(panier, ligneId);
        panier.getLignes().remove(ligne);
        return save(panier);
    }

    @Transactional
    public void viderPanier(Long userId) {
        Panier panier = getOrCreate(userId);
        panier.getLignes().clear();
        panier.setCodeCoupon(null);
        save(panier);
    }

    // ----- utilitaires -----
    private Panier getOrCreate(Long userId) {
        return panierRepository.findByUserId(userId)
                .orElseGet(() -> panierRepository.save(new Panier(userId)));
    }

    private LignePanier trouverLigne(Panier panier, Long ligneId) {
        return panier.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ligne de panier introuvable : " + ligneId));
    }

    private PanierDTO save(Panier panier) {
        panier.setDateMaj(LocalDateTime.now());
        return toDTO(panierRepository.save(panier));
    }

    private PanierDTO toDTO(Panier p) {
        var lignes = p.getLignes().stream()
                .map(l -> new LignePanierDTO(l.getId(), l.getProduitId(),
                        l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal()))
                .toList();
        int nb = p.getLignes().stream().mapToInt(LignePanier::getQuantite).sum();
        return new PanierDTO(p.getId(), p.getUserId(), p.getCodeCoupon(), p.getDateMaj(),
                lignes, p.calculerTotal(), nb);
    }
}
