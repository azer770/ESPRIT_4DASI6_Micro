package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.Produit;

import java.util.List;

public interface IProduitService {
    Produit create(Produit produit);
    List<Produit> getAllProduit();
    List<Produit> getProduitsByVendeur(Long vendeurId);
    Produit rattacherAuVendeur(String id, Long vendeurId);
    Produit getProduitById(String id);
    Produit updateProduit(Produit produit, String id);
    Produit deleteProduit(String id);
    List<Produit> getProduitsByCategorie(String idCategorie);
    List<Produit> rechercherParNom(String nom);
    List<Produit> getProduitsStockFaible();   // quantiteStock <= seuilMin
    Produit ajouterStock(String id, int quantite);
}
