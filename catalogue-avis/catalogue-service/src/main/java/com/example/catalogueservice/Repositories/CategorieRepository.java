package com.example.catalogueservice.Repositories;

import com.example.catalogueservice.Entities.Categorie;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends MongoRepository<Categorie, String> {
}
