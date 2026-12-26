package com.example.catalogueavis.Controllers;

import com.example.catalogueavis.Entities.Commentaire;
import com.example.catalogueavis.Entities.StatutCommentaire;
import com.example.catalogueavis.Service.ICommentaireService;
import com.example.catalogueavis.security.KeycloakJwtUtils;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/commentaire")
public class CommentaireRestController {

    private final ICommentaireService commentaireService;

    @PostMapping("/ajouterCommentaireEtAffecter/{idProduit}")
    Commentaire ajouterCommentaireEtAffecter(@RequestBody Commentaire commentaire,
                                             @PathVariable("idProduit") String idProduit,
                                             Authentication authentication) {
        Long tokenUserId = KeycloakJwtUtils.extractUserId(authentication);
        if (tokenUserId != null) {
            commentaire.setUtilisateurId(tokenUserId);
        }
        return commentaireService.addCommentaireToProduit(commentaire, idProduit);
    }

    @GetMapping("/afficherCommentairesParProduit/{idProduit}")
    List<Commentaire> afficherCommentairesParProduit(@PathVariable("idProduit") String idProduit) {
        return commentaireService.getCommentairesByProduit(idProduit);
    }

    @GetMapping("/afficherCommentairesApprouves/{idProduit}")
    List<Commentaire> afficherCommentairesApprouves(@PathVariable("idProduit") String idProduit) {
        return commentaireService.getCommentairesApprouves(idProduit);
    }

    @GetMapping("/afficherCommentairesParStatut/{statut}")
    List<Commentaire> afficherCommentairesParStatut(@PathVariable("statut") StatutCommentaire statut) {
        return commentaireService.getCommentairesByStatut(statut);
    }

    // statut = EN_ATTENTE | APPROUVE | REJETE
    @PutMapping("/modererCommentaire/{idCommentaire}")
    Commentaire modererCommentaire(@PathVariable("idCommentaire") String id, @RequestParam("statut") StatutCommentaire statut) {
        return commentaireService.modererCommentaire(id, statut);
    }

    @DeleteMapping("/supprimerCommentaire/{idCommentaire}")
    Commentaire supprimerCommentaire(@PathVariable("idCommentaire") String id) {
        return commentaireService.deleteCommentaire(id);
    }
}
