package com.example.catalogueservice.Service;

import com.example.catalogueservice.Entities.*;
import com.example.catalogueservice.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@Service
public class CategorieServiceImplementation implements ICategorieService {
    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    @Override
    public Categorie create(Categorie categorie) {
        categorie.setIdCategorie(null);
        return categorieRepository.save(categorie);
    }

    @Override
    public List<Categorie> getAllCategorie() {
        return categorieRepository.findAll();
    }

    @Override
    public Categorie getCategorieById(String id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categorie introuvable : " + id));
    }

    @Override
    public Categorie updateCategorie(Categorie categorie, String id) {
        getCategorieById(id);
        categorie.setIdCategorie(id);
        return categorieRepository.save(categorie);
    }

    @Override
    public Categorie deleteCategorie(String id) {
        Categorie categorie = getCategorieById(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer : la categorie contient des produits");
        }
        categorieRepository.deleteById(id);
        return categorie;
    }
}
