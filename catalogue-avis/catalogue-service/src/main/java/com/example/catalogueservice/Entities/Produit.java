package com.example.catalogueservice.Entities;

import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "produits")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Produit {
    @Id
    String idProduit;
    String nom;
    String description;
    Double prix;
    Integer quantiteStock;
    Integer seuilMin;
    LocalDateTime dateCreation;
    String categorieId;   // Categorie 1 --- 0..* Produit
    Long vendeurId;
    Double noteMoyenne;
    Integer nombreAvis;
}
