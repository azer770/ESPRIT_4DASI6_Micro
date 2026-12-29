package com.example.avisservice.Service;

import com.example.avisservice.Entities.Commentaire;
import com.example.avisservice.Entities.StatutCommentaire;

import java.util.List;

public interface ICommentaireService {
    Commentaire addCommentaireToProduit(Commentaire commentaire, String idProduit);
    List<Commentaire> getCommentairesByProduit(String idProduit);
    List<Commentaire> getCommentairesApprouves(String idProduit);
    List<Commentaire> getCommentairesByStatut(StatutCommentaire statut);
    Commentaire modererCommentaire(String idCommentaire, StatutCommentaire statut);
    Commentaire deleteCommentaire(String idCommentaire);
}
