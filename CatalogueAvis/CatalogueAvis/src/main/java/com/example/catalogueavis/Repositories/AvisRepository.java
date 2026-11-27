package com.example.catalogueavis.Repositories;

import com.example.catalogueavis.Entities.Avis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvisRepository extends MongoRepository<Avis, String> {
    List<Avis> findByProduitId(String produitId);
    void deleteByProduitId(String produitId);
}
