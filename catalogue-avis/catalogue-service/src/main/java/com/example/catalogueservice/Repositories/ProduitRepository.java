package com.example.catalogueservice.Repositories;

import com.example.catalogueservice.Entities.Produit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends MongoRepository<Produit, String> {
    List<Produit> findByCategorieId(String categorieId);
    List<Produit> findByNomContainingIgnoreCase(String nom);
    List<Produit> findByVendeurId(Long vendeurId);
    List<Produit> findByVendeurIdIsNull();
    boolean existsByNomIgnoreCaseAndCategorieId(String nom, String categorieId);
    boolean existsByNomIgnoreCaseAndCategorieIdAndIdProduitNot(String nom, String categorieId, String idProduit);
    boolean existsByCategorieId(String categorieId);
}
