package com.example.avisservice.Service;

import com.example.avisservice.Entities.*;
import com.example.avisservice.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class CommentaireServiceImplementation implements ICommentaireService {
    private final CommentaireRepository commentaireRepository;
    private final VerificationProduit verificationProduit;

    private Commentaire getById(String id) {
        return commentaireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commentaire introuvable : " + id));
    }

    @Override
    public Commentaire addCommentaireToProduit(Commentaire commentaire, String idProduit) {
        verificationProduit.verifierExistence(idProduit);   // S1
        commentaire.setIdCommentaire(null);
        commentaire.setProduitId(idProduit);
        commentaire.setDateCommentaire(LocalDateTime.now());
        commentaire.setStatut(StatutCommentaire.EN_ATTENTE);   // modéré avant publication
        return commentaireRepository.save(commentaire);
    }

    @Override
    public List<Commentaire> getCommentairesByProduit(String idProduit) {
        return commentaireRepository.findByProduitId(idProduit);
    }

    @Override
    public List<Commentaire> getCommentairesApprouves(String idProduit) {
        return commentaireRepository.findByProduitIdAndStatut(idProduit, StatutCommentaire.APPROUVE);
    }

    @Override
    public List<Commentaire> getCommentairesByStatut(StatutCommentaire statut) {
        return commentaireRepository.findByStatut(statut);
    }

    @Override
    public Commentaire modererCommentaire(String idCommentaire, StatutCommentaire statut) {
        Commentaire commentaire = getById(idCommentaire);
        commentaire.setStatut(statut);
        return commentaireRepository.save(commentaire);
    }

    @Override
    public Commentaire deleteCommentaire(String idCommentaire) {
        Commentaire commentaire = getById(idCommentaire);
        commentaireRepository.deleteById(idCommentaire);
        return commentaire;
    }
}
