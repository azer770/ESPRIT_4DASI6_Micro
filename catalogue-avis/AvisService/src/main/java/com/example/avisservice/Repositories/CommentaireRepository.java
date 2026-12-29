package com.example.avisservice.Repositories;

import com.example.avisservice.Entities.Commentaire;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.avisservice.Entities.StatutCommentaire;
import java.util.List;

@Repository
public interface CommentaireRepository extends MongoRepository<Commentaire, String> {
    List<Commentaire> findByProduitId(String produitId);
    List<Commentaire> findByProduitIdAndStatut(String produitId, StatutCommentaire statut);
    List<Commentaire> findByStatut(StatutCommentaire statut);
    void deleteByProduitId(String produitId);
}
