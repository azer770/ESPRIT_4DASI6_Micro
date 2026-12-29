package com.example.catalogueavis.Service;

import com.example.catalogueavis.Entities.Produit;
import com.example.catalogueavis.client.CommentaireDTO;

import java.util.List;

public record ProduitDetail(Produit produit, boolean avisDisponible, Double noteMoyenne,
                            List<CommentaireDTO> commentaires) {
}
