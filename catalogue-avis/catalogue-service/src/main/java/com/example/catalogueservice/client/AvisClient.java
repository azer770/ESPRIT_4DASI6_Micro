package com.example.catalogueservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "AvisService", path = "/AvisService")
public interface AvisClient {

    @GetMapping("/avis/moyenneNotes/{id}")
    Double moyenneNotes(@PathVariable("id") String idProduit);

    @GetMapping("/commentaire/afficherCommentairesApprouves/{id}")
    List<CommentaireDTO> commentairesApprouves(@PathVariable("id") String idProduit);
}
