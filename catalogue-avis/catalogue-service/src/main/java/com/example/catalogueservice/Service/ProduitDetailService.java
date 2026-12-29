package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.Produit;
import com.example.catalogueservice.client.AvisClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProduitDetailService {
    private final IProduitService produitService;
    private final AvisClient avisClient;

    // S2 : réponse dégradée si le service Avis ne répond pas
    public ProduitDetail detail(String idProduit) {
        Produit produit = produitService.getProduitById(idProduit);
        try {
            return new ProduitDetail(produit, true,
                    avisClient.moyenneNotes(idProduit),
                    avisClient.commentairesApprouves(idProduit));
        } catch (FeignException e) {
            log.warn("Service Avis indisponible : {}", e.getMessage());
            return new ProduitDetail(produit, false, produit.getNoteMoyenne(), List.of());
        }
    }
}
