package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.Commentaire;
import com.example.catalogueavis.Entities.StatutCommentaire;

import java.util.List;

public interface ICommentaireService {
    Commentaire addCommentaireToProduit(Commentaire commentaire, String idProduit);
    List<Commentaire> getCommentairesByProduit(String idProduit);
    List<Commentaire> getCommentairesApprouves(String idProduit);
    List<Commentaire> getCommentairesByStatut(StatutCommentaire statut);
    Commentaire modererCommentaire(String idCommentaire, StatutCommentaire statut);
    Commentaire deleteCommentaire(String idCommentaire);
}
