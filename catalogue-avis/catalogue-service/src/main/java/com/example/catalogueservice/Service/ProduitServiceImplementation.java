package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.*;
import com.example.catalogueservice.Repositories.*;
import com.example.catalogueservice.messaging.ProductEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ProduitServiceImplementation implements IProduitService {
    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;
    private final ImageProduitRepository imageProduitRepository;
    private final ProductEventPublisher productEventPublisher;

    private void verifierCategorie(String categorieId) {
        if (categorieId != null && !categorieRepository.existsById(categorieId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categorie introuvable : " + categorieId);
        }
    }

    @Override
    public Produit create(Produit produit) {
        verifierCategorie(produit.getCategorieId());
        verifierNomUnique(produit, null);
        produit.setIdProduit(null);
        produit.setDateCreation(LocalDateTime.now());
        produit.setNoteMoyenne(0.0);
        produit.setNombreAvis(0);
        return produitRepository.save(produit);
    }

    @Override
    public List<Produit> getAllProduit() {
        return produitRepository.findAll().stream()
                .filter(p -> p.getQuantiteStock() != null && p.getQuantiteStock() > 0)
                .toList();
    }

    @Override
    public List<Produit> getProduitsByVendeur(Long vendeurId) {
        List<Produit> produits = new java.util.ArrayList<>(produitRepository.findByVendeurId(vendeurId));
        produits.addAll(produitRepository.findByVendeurIdIsNull());
        return produits;
    }

    @Override
    public Produit rattacherAuVendeur(String id, Long vendeurId) {
        Produit produit = getProduitById(id);
        if (produit.getVendeurId() != null && !produit.getVendeurId().equals(vendeurId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet article est déjà rattaché à un autre vendeur.");
        }
        produit.setVendeurId(vendeurId);
        return produitRepository.save(produit);
    }

    @Override
    public Produit getProduitById(String id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
    }

    @Override
    public Produit updateProduit(Produit produit, String id) {
        Produit existant = getProduitById(id);
        verifierCategorie(produit.getCategorieId());
        produit.setVendeurId(existant.getVendeurId());
        verifierNomUnique(produit, id);
        produit.setIdProduit(id);
        produit.setDateCreation(existant.getDateCreation());
        produit.setNoteMoyenne(existant.getNoteMoyenne());
        produit.setNombreAvis(existant.getNombreAvis());
        return produitRepository.save(produit);
    }

    @Override
    public Produit deleteProduit(String id) {
        Produit produit = getProduitById(id);
        // suppression en cascade des éléments liés
        imageProduitRepository.deleteByProduitId(id);
        produitRepository.deleteById(id);
        productEventPublisher.productDeleted(id);
        return produit;
    }

    @Override
    public List<Produit> getProduitsByCategorie(String idCategorie) {
        return produitRepository.findByCategorieId(idCategorie).stream()
                .filter(p -> p.getQuantiteStock() != null && p.getQuantiteStock() > 0)
                .toList();
    }

    @Override
    public List<Produit> rechercherParNom(String nom) {
        return produitRepository.findByNomContainingIgnoreCase(nom).stream()
                .filter(p -> p.getQuantiteStock() != null && p.getQuantiteStock() > 0)
                .toList();
    }

    @Override
    public List<Produit> getProduitsStockFaible() {
        return produitRepository.findAll().stream()
                .filter(p -> p.getQuantiteStock() != null && p.getSeuilMin() != null
                        && p.getQuantiteStock() <= p.getSeuilMin())
                .toList();
    }

    @Override
    public Produit ajouterStock(String id, int quantite) {
        Produit produit = getProduitById(id);
        int stock = (produit.getQuantiteStock() == null ? 0 : produit.getQuantiteStock()) + quantite;
        if (stock < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuffisant");
        }
        produit.setQuantiteStock(stock);
        return produitRepository.save(produit);
    }

    private void verifierNomUnique(Produit produit, String idExclu) {
        if (produit.getNom() == null || produit.getNom().isBlank()) return;
        boolean existe = idExclu == null
                ? produitRepository.existsByNomIgnoreCaseAndCategorieId(produit.getNom().trim(), produit.getCategorieId())
                : produitRepository.existsByNomIgnoreCaseAndCategorieIdAndIdProduitNot(
                        produit.getNom().trim(), produit.getCategorieId(), idExclu);
        if (existe) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un article de ce nom existe déjà dans cette catégorie.");
        }
        produit.setNom(produit.getNom().trim());
    }
}
