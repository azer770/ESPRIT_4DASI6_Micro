# CatalogueAvis – Microservice Catalogue et Avis (Spring Boot 4 + MongoDB)

## Lancer
1. Démarrer MongoDB (local ou Docker) :
   `docker run -d -p 27017:27017 --name mongo mongo`
2. Ouvrir le projet dans IntelliJ (pom.xml) puis lancer `CatalogueAvisApplication`
   (ou `./mvnw spring-boot:run`).
3. Swagger : http://localhost:8081/CatalogueAvis/swagger-ui/index.html

Config : `src/main/resources/application.properties` (`spring.mongodb.uri`, port 8081).

## Diagramme -> Mongo
- Collections : `categories`, `produits`, `images_produit`, `commentaires`, `avis`
- Les ids sont des `String` (ObjectId MongoDB) au lieu de `Long`.
- Les relations 1..0..* sont des références par id (`categorieId`, `produitId`).
- `Note` = UN..CINQ (valeur 1..5), `StatutCommentaire` = EN_ATTENTE / APPROUVE / REJETE.

## Endpoints
| Ressource | Endpoints |
|---|---|
| /categorie | ajouterCategorie, afficherCategorie/{id}, afficherListCategorie, mettreAJourCategorie/{id}, supprimerCategorie/{id} |
| /produit | ajouterProduit, afficherProduit/{id}, afficherListProduit, mettreAJourProduit/{id}, supprimerProduit/{id}, afficherProduitsParCategorie/{idCategorie}, rechercherProduit?nom=, afficherProduitsStockFaible, ajouterStock/{id}?quantite= |
| /imageProduit | ajouterImageEtAffecter/{idProduit}, afficherImagesParProduit/{idProduit}, supprimerImage/{id} |
| /commentaire | ajouterCommentaireEtAffecter/{idProduit}, afficherCommentairesParProduit/{idProduit}, afficherCommentairesApprouves/{idProduit}, afficherCommentairesParStatut/{statut}, modererCommentaire/{id}?statut=, supprimerCommentaire/{id} |
| /avis | ajouterAvisEtAffecter/{idProduit}, afficherAvisParProduit/{idProduit}, moyenneNotes/{idProduit}, supprimerAvis/{id} |

## Exemples JSON
Categorie : `{"nom":"Laptops","description":"Ordinateurs portables"}`
Produit : `{"nom":"HP 15","description":"i5 16Go","prix":2300.0,"quantiteStock":10,"seuilMin":3,"categorieId":"<idCategorie>"}`
Commentaire : `{"contenu":"Très bon produit","utilisateurId":1}`
Avis : `{"note":"CINQ","utilisateurId":1}`
