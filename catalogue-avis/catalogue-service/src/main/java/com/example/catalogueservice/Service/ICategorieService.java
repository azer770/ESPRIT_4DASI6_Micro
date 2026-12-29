package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.Categorie;

import java.util.List;

public interface ICategorieService {
    Categorie create(Categorie categorie);
    List<Categorie> getAllCategorie();
    Categorie getCategorieById(String id);
    Categorie updateCategorie(Categorie categorie, String id);
    Categorie deleteCategorie(String id);
}
