package com.example.catalogueservice.Entities;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "images_produit")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ImageProduit {
    @Id
    String idImage;
    String url;
    String nomFichier;
    String produitId;     // Produit 1 --- 0..* ImageProduit
}
