package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.*;
import com.example.catalogueavis.Repositories.*;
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
    private final CommentaireRepository commentaireRepository;
    private final AvisRepository avisRepository;

    private void verifierCategorie(String categorieId) {
        if (categorieId != null && !categorieRepository.existsById(categorieId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categorie introuvable : " + categorieId);
        }
    }

    @Override
    public Produit create(Produit produit) {
        verifierCategorie(produit.getCategorieId());
        produit.setIdProduit(null);
        produit.setDateCreation(LocalDateTime.now());
        return produitRepository.save(produit);
    }

    @Override
    public List<Produit> getAllProduit() {
        return produitRepository.findAll();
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
        produit.setIdProduit(id);
        produit.setDateCreation(existant.getDateCreation());
        return produitRepository.save(produit);
    }

    @Override
    public Produit deleteProduit(String id) {
        Produit produit = getProduitById(id);
        // suppression en cascade des éléments liés
        imageProduitRepository.deleteByProduitId(id);
        commentaireRepository.deleteByProduitId(id);
        avisRepository.deleteByProduitId(id);
        produitRepository.deleteById(id);
        return produit;
    }

    @Override
    public List<Produit> getProduitsByCategorie(String idCategorie) {
        return produitRepository.findByCategorieId(idCategorie);
    }

    @Override
    public List<Produit> rechercherParNom(String nom) {
        return produitRepository.findByNomContainingIgnoreCase(nom);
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
}
