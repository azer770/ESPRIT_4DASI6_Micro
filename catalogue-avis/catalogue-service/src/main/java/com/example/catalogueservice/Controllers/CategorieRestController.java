package com.example.catalogueservice.Controllers;

import com.example.catalogueservice.Entities.Categorie;
import com.example.catalogueservice.Service.ICategorieService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/categorie")
public class CategorieRestController {

    private final ICategorieService categorieService;

    @PostMapping("/ajouterCategorie")
    Categorie ajouterCategorie(@RequestBody Categorie categorie) {
        return categorieService.create(categorie);
    }

    @GetMapping("/afficherCategorie/{idCategorie}")
    Categorie afficherCategorie(@PathVariable("idCategorie") String id) {
        return categorieService.getCategorieById(id);
    }

    @GetMapping("/afficherListCategorie")
    List<Categorie> afficherListCategorie() {
        return categorieService.getAllCategorie();
    }

    @PutMapping("/mettreAJourCategorie/{idCategorie}")
    Categorie mettreAJourCategorie(@RequestBody Categorie categorie, @PathVariable("idCategorie") String id) {
        return categorieService.updateCategorie(categorie, id);
    }

    @DeleteMapping("/supprimerCategorie/{idCategorie}")
    Categorie supprimerCategorie(@PathVariable("idCategorie") String id) {
        return categorieService.deleteCategorie(id);
    }
}
