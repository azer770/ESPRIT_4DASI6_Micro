package com.example.avisservice.Controllers;

import com.example.avisservice.Entities.Avis;
import com.example.avisservice.Service.IAvisService;
import com.example.avisservice.security.KeycloakJwtUtils;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/avis")
public class AvisRestController {

    private final IAvisService avisService;

    @PostMapping("/ajouterAvisEtAffecter/{idProduit}")
    Avis ajouterAvisEtAffecter(@RequestBody Avis avis,
                               @PathVariable("idProduit") String idProduit,
                               Authentication authentication) {
        Long tokenUserId = KeycloakJwtUtils.extractUserId(authentication);
        if (tokenUserId != null) {
            avis.setUtilisateurId(tokenUserId);
        }
        return avisService.addAvisToProduit(avis, idProduit);
    }

    @GetMapping("/afficherAvisParProduit/{idProduit}")
    List<Avis> afficherAvisParProduit(@PathVariable("idProduit") String idProduit) {
        return avisService.getAvisByProduit(idProduit);
    }

    @GetMapping("/moyenneNotes/{idProduit}")
    Double moyenneNotes(@PathVariable("idProduit") String idProduit) {
        return avisService.getMoyenneNotes(idProduit);
    }

    @DeleteMapping("/supprimerAvis/{idAvis}")
    Avis supprimerAvis(@PathVariable("idAvis") String idAvis) {
        return avisService.deleteAvis(idAvis);
    }
}
