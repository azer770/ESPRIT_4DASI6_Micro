package com.example.catalogueavis.Repositories;

import com.example.catalogueavis.Entities.Produit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends MongoRepository<Produit, String> {
    List<Produit> findByCategorieId(String categorieId);
    List<Produit> findByNomContainingIgnoreCase(String nom);
    boolean existsByCategorieId(String categorieId);
}
