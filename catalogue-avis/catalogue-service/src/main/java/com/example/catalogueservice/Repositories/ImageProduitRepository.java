package com.example.catalogueservice.Repositories;

import com.example.catalogueservice.Entities.ImageProduit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageProduitRepository extends MongoRepository<ImageProduit, String> {
    List<ImageProduit> findByProduitId(String produitId);
    void deleteByProduitId(String produitId);
}
