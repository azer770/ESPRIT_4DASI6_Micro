package com.example.catalogueavis.Entities;

import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "commentaires")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Commentaire {
    @Id
    String idCommentaire;
    String contenu;
    LocalDateTime dateCommentaire;
    StatutCommentaire statut;
    Long utilisateurId;   // id de l'utilisateur (autre microservice)
    String produitId;     // Produit 1 --- 0..* Commentaire
}
