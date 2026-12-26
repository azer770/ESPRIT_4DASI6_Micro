package com.example.catalogueavis.Repositories;

import com.example.catalogueavis.Entities.Categorie;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends MongoRepository<Categorie, String> {
}
