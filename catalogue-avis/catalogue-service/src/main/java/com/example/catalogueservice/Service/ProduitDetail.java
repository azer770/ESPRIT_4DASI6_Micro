package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.Produit;
import com.example.catalogueservice.client.CommentaireDTO;

import java.util.List;

public record ProduitDetail(Produit produit, boolean avisDisponible, Double noteMoyenne,
                            List<CommentaireDTO> commentaires) {
}
